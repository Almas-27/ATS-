package com.ats.service;

import com.ats.dto.application.*;
import com.ats.dto.common.PageResponse;
import com.ats.entity.*;
import com.ats.entity.enums.ApplicationStatus;
import com.ats.entity.enums.JobStatus;
import com.ats.entity.enums.Role;
import com.ats.exception.*;
import com.ats.mapper.AtsMapper;
import com.ats.repository.*;
import com.ats.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final CandidateService candidateService;
    private final JobService jobService;
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final SkillMatchService skillMatchService;
    private final AtsMapper mapper;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            ApplicationStatusHistoryRepository historyRepository,
            CandidateService candidateService,
            JobService jobService,
            ResumeRepository resumeRepository,
            UserRepository userRepository,
            SkillMatchService skillMatchService,
            AtsMapper mapper
    ) {
        this.applicationRepository = applicationRepository;
        this.historyRepository = historyRepository;
        this.candidateService = candidateService;
        this.jobService = jobService;
        this.resumeRepository = resumeRepository;
        this.userRepository = userRepository;
        this.skillMatchService = skillMatchService;
        this.mapper = mapper;
    }

    @Transactional
    public ApplicationResponse apply(ApplicationCreateRequest request, UserPrincipal principal) {
        Candidate candidate = candidateService.findByUserId(principal.getId());
        Job job = jobService.findJob(request.jobId());

        if (job.getStatus() != JobStatus.OPEN) {
            throw new BadRequestException("This job is no longer accepting applications");
        }
        if (applicationRepository.existsByJobIdAndCandidateId(job.getId(), candidate.getId())) {
            throw new DuplicateResourceException("You have already applied for this job");
        }

        Resume resume = resolveResume(request.resumeId(), candidate);
        MatchResultDTO match = skillMatchService.calculateMatch(job, candidate, resume);

        Application application = new Application();
        application.setJob(job);
        application.setCandidate(candidate);
        application.setResume(resume);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setMatchScore(match.score());
        application.setMatchExplanation(match.explanation());
        application.setCoverLetter(request.coverLetter());
        application = applicationRepository.save(application);

        User actor = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        historyRepository.save(new ApplicationStatusHistory(
                application, null, ApplicationStatus.APPLIED, actor, "Application submitted by candidate"
        ));

        return mapper.toApplicationResponse(application);
    }

    @Transactional(readOnly = true)
    public PageResponse<ApplicationResponse> getMyApplications(UserPrincipal principal, Pageable pageable) {
        Candidate candidate = candidateService.findByUserId(principal.getId());
        Page<Application> page = applicationRepository.findByCandidateId(candidate.getId(), pageable);
        return PageResponse.from(page, mapper::toApplicationResponse);
    }

    @Transactional(readOnly = true)
    public PageResponse<ApplicationResponse> getApplicationsForRecruiter(
            UserPrincipal principal,
            ApplicationStatus status,
            Long jobId,
            Pageable pageable
    ) {
        if (jobId != null) {
            Job job = jobService.findJob(jobId);
            jobService.verifyOwnership(job, principal);
            return PageResponse.from(applicationRepository.findByJobId(jobId, pageable), mapper::toApplicationResponse);
        }

        if (principal.getRole() == Role.ADMIN) {
            Page<Application> page = status == null
                    ? applicationRepository.findAll(pageable)
                    : applicationRepository.findByStatus(status, pageable);
            return PageResponse.from(page, mapper::toApplicationResponse);
        }

        Long recruiterId = jobService.getRecruiterIdOrThrow(principal);
        Page<Application> page = status == null
                ? applicationRepository.findByJobRecruiterId(recruiterId, pageable)
                : applicationRepository.findByJobRecruiterIdAndStatus(recruiterId, status, pageable);
        return PageResponse.from(page, mapper::toApplicationResponse);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getById(Long applicationId, UserPrincipal principal) {
        Application app = findApplication(applicationId);
        verifyReadAccess(app, principal);
        return mapper.toApplicationResponse(app);
    }

    @Transactional
    public ApplicationResponse updateStatus(
            Long applicationId,
            ApplicationStatusUpdateRequest request,
            UserPrincipal principal
    ) {
        Application app = findApplication(applicationId);
        jobService.verifyOwnership(app.getJob(), principal);

        ApplicationStatus current = app.getStatus();
        ApplicationStatus target = request.status();

        if (!current.canTransitionTo(target)) {
            throw new InvalidStatusTransitionException(
                    "Invalid status transition from " + current + " to " + target
            );
        }

        app.setStatus(target);
        app = applicationRepository.save(app);

        User actor = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        historyRepository.save(new ApplicationStatusHistory(
                app, current, target, actor, request.remarks()
        ));

        return mapper.toApplicationResponse(app);
    }

    @Transactional(readOnly = true)
    public List<ApplicationHistoryResponse> getHistory(Long applicationId, UserPrincipal principal) {
        Application app = findApplication(applicationId);
        verifyReadAccess(app, principal);
        return historyRepository.findByApplicationIdOrderByChangedAtAsc(applicationId)
                .stream()
                .map(mapper::toHistoryResponse)
                .toList();
    }

    public Application findApplication(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
    }

    private void verifyReadAccess(Application app, UserPrincipal principal) {
        if (principal.getRole() == Role.ADMIN) {
            return;
        }
        if (principal.getRole() == Role.CANDIDATE
                && !app.getCandidate().getUser().getId().equals(principal.getId())) {
            throw new ForbiddenException("You do not have access to this application");
        }
        if (principal.getRole() == Role.RECRUITER
                && !app.getJob().getRecruiter().getUser().getId().equals(principal.getId())) {
            throw new ForbiddenException("You do not have access to this application");
        }
    }

    private Resume resolveResume(Long resumeId, Candidate candidate) {
        if (resumeId != null) {
            Resume resume = resumeRepository.findById(resumeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + resumeId));
            if (!resume.getCandidate().getId().equals(candidate.getId())) {
                throw new ForbiddenException("Selected resume does not belong to you");
            }
            return resume;
        }
        return resumeRepository
                .findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(candidate.getId())
                .orElse(null);
    }
}
