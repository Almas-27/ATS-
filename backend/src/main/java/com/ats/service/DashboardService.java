package com.ats.service;

import com.ats.dto.dashboard.DashboardStatsResponse;
import com.ats.entity.Candidate;
import com.ats.entity.Recruiter;
import com.ats.entity.enums.ApplicationStatus;
import com.ats.entity.enums.JobStatus;
import com.ats.entity.enums.Role;
import com.ats.exception.ResourceNotFoundException;
import com.ats.repository.*;
import com.ats.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class DashboardService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final RecruiterRepository recruiterRepository;
    private final CandidateRepository candidateRepository;

    public DashboardService(
            JobRepository jobRepository,
            UserRepository userRepository,
            ApplicationRepository applicationRepository,
            InterviewRepository interviewRepository,
            RecruiterRepository recruiterRepository,
            CandidateRepository candidateRepository
    ) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.interviewRepository = interviewRepository;
        this.recruiterRepository = recruiterRepository;
        this.candidateRepository = candidateRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getStats(UserPrincipal principal) {
        if (principal.getRole() == Role.ADMIN) {
            return buildAdminStats();
        }
        if (principal.getRole() == Role.RECRUITER) {
            Recruiter recruiter = recruiterRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));
            return buildRecruiterStats(recruiter.getId());
        }
        Candidate candidate = candidateRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));
        return buildCandidateStats(candidate.getId());
    }

    private DashboardStatsResponse buildAdminStats() {
        long totalJobs = jobRepository.count();
        long openJobs = jobRepository.countByStatus(JobStatus.OPEN);
        long totalCandidates = userRepository.countByRole(Role.CANDIDATE);
        long totalRecruiters = userRepository.countByRole(Role.RECRUITER);
        long totalApps = applicationRepository.count();
        long applied = applicationRepository.countByStatus(ApplicationStatus.APPLIED);
        long shortlisted = applicationRepository.countByStatus(ApplicationStatus.SHORTLISTED);
        long interviewing = applicationRepository.countByStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
        long selected = applicationRepository.countByStatus(ApplicationStatus.SELECTED);
        long rejected = applicationRepository.countByStatus(ApplicationStatus.REJECTED);
        long upcoming = interviewRepository.countByScheduledAtAfter(LocalDateTime.now());

        return compose(totalJobs, openJobs, totalCandidates, totalRecruiters,
                totalApps, applied, shortlisted, interviewing, selected, rejected, upcoming);
    }

    private DashboardStatsResponse buildRecruiterStats(Long recruiterId) {
        long totalJobs = jobRepository.countByRecruiterId(recruiterId);
        long openJobs = jobRepository.countByRecruiterIdAndStatus(recruiterId, JobStatus.OPEN);
        long totalCandidates = userRepository.countByRole(Role.CANDIDATE);
        long totalApps = applicationRepository.countByJobRecruiterId(recruiterId);
        long applied = applicationRepository.countByJobRecruiterIdAndStatus(recruiterId, ApplicationStatus.APPLIED);
        long shortlisted = applicationRepository.countByJobRecruiterIdAndStatus(recruiterId, ApplicationStatus.SHORTLISTED);
        long interviewing = applicationRepository.countByJobRecruiterIdAndStatus(recruiterId, ApplicationStatus.INTERVIEW_SCHEDULED);
        long selected = applicationRepository.countByJobRecruiterIdAndStatus(recruiterId, ApplicationStatus.SELECTED);
        long rejected = applicationRepository.countByJobRecruiterIdAndStatus(recruiterId, ApplicationStatus.REJECTED);
        long upcoming = interviewRepository.countByApplicationJobRecruiterIdAndScheduledAtAfter(recruiterId, LocalDateTime.now());

        return compose(totalJobs, openJobs, totalCandidates, 1,
                totalApps, applied, shortlisted, interviewing, selected, rejected, upcoming);
    }

    private DashboardStatsResponse buildCandidateStats(Long candidateId) {
        long openJobs = jobRepository.countByStatus(JobStatus.OPEN);
        long totalApps = applicationRepository.countByCandidateId(candidateId);
        long applied = applicationRepository.countByCandidateIdAndStatus(candidateId, ApplicationStatus.APPLIED);
        long shortlisted = applicationRepository.countByCandidateIdAndStatus(candidateId, ApplicationStatus.SHORTLISTED);
        long interviewing = applicationRepository.countByCandidateIdAndStatus(candidateId, ApplicationStatus.INTERVIEW_SCHEDULED);
        long selected = applicationRepository.countByCandidateIdAndStatus(candidateId, ApplicationStatus.SELECTED);
        long rejected = applicationRepository.countByCandidateIdAndStatus(candidateId, ApplicationStatus.REJECTED);
        long upcoming = interviewRepository.countByApplicationCandidateIdAndScheduledAtAfter(candidateId, LocalDateTime.now());

        return compose(openJobs, openJobs, 1, 0,
                totalApps, applied, shortlisted, interviewing, selected, rejected, upcoming);
    }

    private DashboardStatsResponse compose(
            long totalJobs, long openJobs, long totalCandidates, long totalRecruiters,
            long totalApps, long applied, long shortlisted, long interviewing,
            long selected, long rejected, long upcoming
    ) {
        Map<String, Long> pipeline = new LinkedHashMap<>();
        pipeline.put("APPLIED", applied);
        pipeline.put("SHORTLISTED", shortlisted);
        pipeline.put("INTERVIEW_SCHEDULED", interviewing);
        pipeline.put("SELECTED", selected);
        pipeline.put("REJECTED", rejected);

        long progressedPastApplied = shortlisted + interviewing + selected;
        return new DashboardStatsResponse(
                totalJobs, openJobs, totalCandidates, totalRecruiters,
                totalApps, applied, shortlisted, interviewing, selected, rejected, upcoming,
                rate(progressedPastApplied, totalApps),
                rate(interviewing + selected, totalApps),
                rate(selected, totalApps),
                pipeline
        );
    }

    private double rate(long part, long total) {
        if (total == 0) return 0.0;
        return BigDecimal.valueOf(part * 100.0 / total)
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
