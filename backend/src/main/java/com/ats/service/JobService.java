package com.ats.service;

import com.ats.dto.common.PageResponse;
import com.ats.dto.job.JobRequest;
import com.ats.dto.job.JobResponse;
import com.ats.dto.job.JobSkillRequest;
import com.ats.entity.Job;
import com.ats.entity.JobSkill;
import com.ats.entity.Recruiter;
import com.ats.entity.Skill;
import com.ats.entity.enums.EmploymentType;
import com.ats.entity.enums.JobStatus;
import com.ats.entity.enums.Role;
import com.ats.exception.BadRequestException;
import com.ats.exception.ForbiddenException;
import com.ats.exception.ResourceNotFoundException;
import com.ats.mapper.AtsMapper;
import com.ats.repository.ApplicationRepository;
import com.ats.repository.JobRepository;
import com.ats.repository.RecruiterRepository;
import com.ats.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final RecruiterRepository recruiterRepository;
    private final ApplicationRepository applicationRepository;
    private final SkillService skillService;
    private final AtsMapper mapper;

    public JobService(
            JobRepository jobRepository,
            RecruiterRepository recruiterRepository,
            ApplicationRepository applicationRepository,
            SkillService skillService,
            AtsMapper mapper
    ) {
        this.jobRepository = jobRepository;
        this.recruiterRepository = recruiterRepository;
        this.applicationRepository = applicationRepository;
        this.skillService = skillService;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<JobResponse> searchJobs(
            String title,
            String location,
            String skill,
            EmploymentType employmentType,
            JobStatus status,
            Pageable pageable
    ) {
        Page<Job> page = jobRepository.searchJobs(
                blankToNull(title),
                blankToNull(location),
                blankToNull(skill),
                employmentType,
                status,
                pageable
        );
        return PageResponse.from(page, job -> mapper.toJobResponse(job, applicationRepository.countByJobId(job.getId())));
    }

    @Transactional(readOnly = true)
    public PageResponse<JobResponse> getMyJobs(UserPrincipal user, Pageable pageable) {
        if (user.getRole() == Role.ADMIN) {
            Page<Job> page = jobRepository.findAll(pageable);
            return PageResponse.from(page, job -> mapper.toJobResponse(job, applicationRepository.countByJobId(job.getId())));
        }
        Recruiter recruiter = recruiterRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));
        Page<Job> page = jobRepository.findByRecruiterId(recruiter.getId(), pageable);
        return PageResponse.from(page, job -> mapper.toJobResponse(job, applicationRepository.countByJobId(job.getId())));
    }

    @Transactional(readOnly = true)
    public JobResponse getById(Long id) {
        Job job = findJob(id);
        return mapper.toJobResponse(job, applicationRepository.countByJobId(job.getId()));
    }

    @Transactional
    public JobResponse create(JobRequest request, UserPrincipal principal) {
        Recruiter recruiter = recruiterRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new BadRequestException("Only users with a recruiter profile can post jobs"));

        validateRanges(request);

        Job job = new Job();
        job.setRecruiter(recruiter);
        applyFields(job, request);
        job = jobRepository.save(job);

        syncSkills(job, request.requiredSkills());
        job = jobRepository.save(job);
        return mapper.toJobResponse(job, 0L);
    }

    @Transactional
    public JobResponse update(Long jobId, JobRequest request, UserPrincipal principal) {
        Job job = findJob(jobId);
        verifyOwnership(job, principal);
        validateRanges(request);

        applyFields(job, request);
        syncSkills(job, request.requiredSkills());
        job = jobRepository.save(job);
        return mapper.toJobResponse(job, applicationRepository.countByJobId(job.getId()));
    }

    @Transactional
    public void delete(Long jobId, UserPrincipal principal) {
        Job job = findJob(jobId);
        verifyOwnership(job, principal);
        jobRepository.delete(job);
    }

    public Job findJob(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
    }

    public Long getRecruiterIdOrThrow(UserPrincipal principal) {
        return recruiterRepository.findByUserId(principal.getId())
                .map(Recruiter::getId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));
    }

    public void verifyOwnership(Job job, UserPrincipal principal) {
        if (principal.getRole() == Role.ADMIN) {
            return;
        }
        Long ownerUserId = job.getRecruiter().getUser().getId();
        if (!ownerUserId.equals(principal.getId())) {
            throw new ForbiddenException("You can only modify your own job postings");
        }
    }

    private void applyFields(Job job, JobRequest request) {
        job.setTitle(request.title().trim());
        job.setDescription(request.description().trim());
        job.setLocation(request.location().trim());
        job.setEmploymentType(request.employmentType());
        job.setMinExperience(request.minExperience());
        job.setMaxExperience(request.maxExperience());
        job.setSalaryMin(request.salaryMin());
        job.setSalaryMax(request.salaryMax());
        job.setStatus(request.status() == null ? JobStatus.OPEN : request.status());
    }

    private void syncSkills(Job job, List<JobSkillRequest> skillRequests) {
        job.getRequiredSkills().clear();
        if (skillRequests == null || skillRequests.isEmpty()) {
            return;
        }
        Set<Long> seenSkillIds = new HashSet<>();
        for (JobSkillRequest req : skillRequests) {
            if (req.skillName() == null || req.skillName().isBlank()) continue;
            Skill skill = skillService.findOrCreate(req.skillName());
            if (seenSkillIds.add(skill.getId())) {
                job.getRequiredSkills().add(new JobSkill(job, skill, req.required(), req.weight()));
            }
        }
    }

    private void validateRanges(JobRequest request) {
        if (request.maxExperience() != null && request.maxExperience() < request.minExperience()) {
            throw new BadRequestException("maxExperience cannot be less than minExperience");
        }
        if (request.salaryMin() != null && request.salaryMax() != null
                && request.salaryMax().compareTo(request.salaryMin()) < 0) {
            throw new BadRequestException("salaryMax cannot be less than salaryMin");
        }
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
