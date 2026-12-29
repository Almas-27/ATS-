package com.ats.mapper;

import com.ats.dto.application.ApplicationHistoryResponse;
import com.ats.dto.application.ApplicationResponse;
import com.ats.dto.auth.UserResponse;
import com.ats.dto.candidate.CandidateProfileResponse;
import com.ats.dto.candidate.CandidateSkillDTO;
import com.ats.dto.interview.InterviewFeedbackResponse;
import com.ats.dto.interview.InterviewResponse;
import com.ats.dto.job.JobResponse;
import com.ats.dto.job.JobSkillResponse;
import com.ats.dto.resume.ResumeResponse;
import com.ats.entity.*;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class AtsMapper {

    public UserResponse toUserResponse(User user, Candidate candidate, Recruiter recruiter) {
        return new UserResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getRole(),
            user.isActive(),
            user.getCreatedAt(),
            candidate != null ? candidate.getId() : null,
            recruiter != null ? recruiter.getId() : null,
            recruiter != null ? recruiter.getCompanyName() : null
        );
    }

    public JobResponse toJobResponse(Job job, long applicationCount) {
        List<JobSkillResponse> skills = job.getRequiredSkills().stream()
            .sorted(Comparator.comparing((JobSkill js) -> !js.isRequired())
                .thenComparing(js -> js.getSkill().getName()))
            .map(js -> new JobSkillResponse(
                js.getSkill().getId(),
                js.getSkill().getName(),
                js.isRequired(),
                js.getWeight()
            ))
            .toList();

        return new JobResponse(
            job.getId(),
            job.getRecruiter().getId(),
            job.getRecruiter().getUser().getFullName(),
            job.getRecruiter().getCompanyName(),
            job.getTitle(),
            job.getDescription(),
            job.getLocation(),
            job.getEmploymentType(),
            job.getMinExperience(),
            job.getMaxExperience(),
            job.getSalaryMin(),
            job.getSalaryMax(),
            job.getStatus(),
            skills,
            applicationCount,
            job.getCreatedAt(),
            job.getUpdatedAt()
        );
    }

    public ResumeResponse toResumeResponse(Resume resume) {
        if (resume == null) return null;
        return new ResumeResponse(
            resume.getId(),
            resume.getCandidate().getId(),
            resume.getFileName(),
            resume.getContentType(),
            resume.getFileSizeBytes(),
            resume.isActive(),
            resume.getUploadedAt()
        );
    }

    public CandidateProfileResponse toCandidateProfileResponse(Candidate candidate, Resume activeResume) {
        List<CandidateSkillDTO> skills = candidate.getSkills().stream()
            .sorted(Comparator.comparing(cs -> cs.getSkill().getName()))
            .map(cs -> new CandidateSkillDTO(
                cs.getSkill().getId(),
                cs.getSkill().getName(),
                cs.getProficiencyLevel()
            ))
            .toList();

        return new CandidateProfileResponse(
            candidate.getId(),
            candidate.getUser().getId(),
            candidate.getUser().getFullName(),
            candidate.getUser().getEmail(),
            candidate.getPhone(),
            candidate.getLocation(),
            candidate.getHeadline(),
            candidate.getYearsOfExperience(),
            candidate.getSummary(),
            candidate.getLinkedinUrl(),
            candidate.getPortfolioUrl(),
            skills,
            toResumeResponse(activeResume),
            candidate.getUpdatedAt()
        );
    }

    public ApplicationResponse toApplicationResponse(Application app) {
        return new ApplicationResponse(
            app.getId(),
            app.getJob().getId(),
            app.getJob().getTitle(),
            app.getJob().getRecruiter().getCompanyName(),
            app.getJob().getLocation(),
            app.getCandidate().getId(),
            app.getCandidate().getUser().getFullName(),
            app.getCandidate().getUser().getEmail(),
            app.getCandidate().getHeadline(),
            app.getCandidate().getYearsOfExperience(),
            app.getResume() != null ? app.getResume().getId() : null,
            app.getResume() != null ? app.getResume().getFileName() : null,
            app.getStatus(),
            app.getMatchScore(),
            app.getMatchExplanation(),
            app.getCoverLetter(),
            app.getStatus().allowedNextStatuses().stream().sorted().toList(),
            app.getAppliedAt(),
            app.getUpdatedAt()
        );
    }

    public ApplicationHistoryResponse toHistoryResponse(ApplicationStatusHistory history) {
        return new ApplicationHistoryResponse(
            history.getId(),
            history.getFromStatus(),
            history.getToStatus(),
            history.getChangedBy().getFullName(),
            history.getChangedBy().getRole().name(),
            history.getRemarks(),
            history.getChangedAt()
        );
    }

    public InterviewFeedbackResponse toFeedbackResponse(InterviewFeedback feedback) {
        return new InterviewFeedbackResponse(
            feedback.getId(),
            feedback.getInterview().getId(),
            feedback.getReviewer().getId(),
            feedback.getReviewer().getFullName(),
            feedback.getTechnicalScore(),
            feedback.getCommunicationScore(),
            feedback.getProblemSolvingScore(),
            feedback.getOverallRating(),
            feedback.getStrengths(),
            feedback.getConcerns(),
            feedback.getRecommendation(),
            feedback.getComments(),
            feedback.getSubmittedAt()
        );
    }

    public InterviewResponse toInterviewResponse(Interview interview, List<InterviewFeedback> feedbacks) {
        Application app = interview.getApplication();
        return new InterviewResponse(
            interview.getId(),
            app.getId(),
            app.getJob().getId(),
            app.getJob().getTitle(),
            app.getJob().getRecruiter().getCompanyName(),
            app.getCandidate().getId(),
            app.getCandidate().getUser().getFullName(),
            app.getCandidate().getUser().getEmail(),
            interview.getRoundName(),
            interview.getScheduledAt(),
            interview.getDurationMinutes(),
            interview.getMode(),
            interview.getMeetingLink(),
            interview.getLocation(),
            interview.getInterviewerName(),
            interview.getInterviewerEmail(),
            interview.getResult(),
            interview.getScheduledBy().getFullName(),
            feedbacks.stream().map(this::toFeedbackResponse).toList(),
            interview.getCreatedAt()
        );
    }
}
