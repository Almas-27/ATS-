package com.ats.service;

import com.ats.dto.common.PageResponse;
import com.ats.dto.interview.*;
import com.ats.entity.*;
import com.ats.entity.enums.ApplicationStatus;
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
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final InterviewFeedbackRepository feedbackRepository;
    private final ApplicationService applicationService;
    private final ApplicationRepository applicationRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final CandidateService candidateService;
    private final RecruiterRepository recruiterRepository;
    private final UserRepository userRepository;
    private final JobService jobService;
    private final AtsMapper mapper;

    public InterviewService(
            InterviewRepository interviewRepository,
            InterviewFeedbackRepository feedbackRepository,
            ApplicationService applicationService,
            ApplicationRepository applicationRepository,
            ApplicationStatusHistoryRepository historyRepository,
            CandidateService candidateService,
            RecruiterRepository recruiterRepository,
            UserRepository userRepository,
            JobService jobService,
            AtsMapper mapper
    ) {
        this.interviewRepository = interviewRepository;
        this.feedbackRepository = feedbackRepository;
        this.applicationService = applicationService;
        this.applicationRepository = applicationRepository;
        this.historyRepository = historyRepository;
        this.candidateService = candidateService;
        this.recruiterRepository = recruiterRepository;
        this.userRepository = userRepository;
        this.jobService = jobService;
        this.mapper = mapper;
    }

    @Transactional
    public InterviewResponse schedule(InterviewCreateRequest request, UserPrincipal principal) {
        Application application = applicationService.findApplication(request.applicationId());
        jobService.verifyOwnership(application.getJob(), principal);

        if (application.getStatus() == ApplicationStatus.REJECTED
                || application.getStatus() == ApplicationStatus.SELECTED) {
            throw new BadRequestException("Cannot schedule an interview for a closed application (" + application.getStatus() + ")");
        }

        User scheduler = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Interview interview = new Interview();
        interview.setApplication(application);
        interview.setRoundName(request.roundName().trim());
        interview.setScheduledAt(request.scheduledAt());
        interview.setDurationMinutes(request.durationMinutes());
        interview.setMode(request.mode());
        interview.setMeetingLink(request.meetingLink());
        interview.setLocation(request.location());
        interview.setInterviewerName(request.interviewerName().trim());
        interview.setInterviewerEmail(request.interviewerEmail().trim().toLowerCase());
        interview.setScheduledBy(scheduler);
        interview = interviewRepository.save(interview);

        // Automatically move application status to INTERVIEW_SCHEDULED if needed
        if (application.getStatus() != ApplicationStatus.INTERVIEW_SCHEDULED) {
            ApplicationStatus previous = application.getStatus();
            application.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
            applicationRepository.save(application);
            historyRepository.save(new ApplicationStatusHistory(
                    application,
                    previous,
                    ApplicationStatus.INTERVIEW_SCHEDULED,
                    scheduler,
                    "Scheduled interview: " + interview.getRoundName()
            ));
        }

        return mapper.toInterviewResponse(interview, List.of());
    }

    @Transactional(readOnly = true)
    public PageResponse<InterviewResponse> listForCurrentUser(UserPrincipal principal, Pageable pageable) {
        Page<Interview> page;
        if (principal.getRole() == Role.ADMIN) {
            page = interviewRepository.findAll(pageable);
        } else if (principal.getRole() == Role.RECRUITER) {
            Recruiter recruiter = recruiterRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));
            page = interviewRepository.findByApplicationJobRecruiterIdOrderByScheduledAtAsc(recruiter.getId(), pageable);
        } else {
            Candidate candidate = candidateService.findByUserId(principal.getId());
            page = interviewRepository.findByApplicationCandidateIdOrderByScheduledAtAsc(candidate.getId(), pageable);
        }

        return PageResponse.from(page, interview ->
                mapper.toInterviewResponse(interview, feedbackRepository.findByInterviewIdOrderBySubmittedAtDesc(interview.getId())));
    }

    @Transactional(readOnly = true)
    public List<InterviewResponse> listByApplication(Long applicationId, UserPrincipal principal) {
        Application app = applicationService.findApplication(applicationId);
        if (principal.getRole() == Role.CANDIDATE
                && !app.getCandidate().getUser().getId().equals(principal.getId())) {
            throw new ForbiddenException("Access denied");
        }
        if (principal.getRole() == Role.RECRUITER) {
            jobService.verifyOwnership(app.getJob(), principal);
        }
        return interviewRepository.findByApplicationIdOrderByScheduledAtAsc(applicationId)
                .stream()
                .map(i -> mapper.toInterviewResponse(i, feedbackRepository.findByInterviewIdOrderBySubmittedAtDesc(i.getId())))
                .toList();
    }

    @Transactional
    public InterviewResponse updateResult(Long interviewId, InterviewResultUpdateRequest request, UserPrincipal principal) {
        Interview interview = findInterview(interviewId);
        jobService.verifyOwnership(interview.getApplication().getJob(), principal);
        interview.setResult(request.result());
        interview = interviewRepository.save(interview);
        return mapper.toInterviewResponse(interview, feedbackRepository.findByInterviewIdOrderBySubmittedAtDesc(interview.getId()));
    }

    @Transactional
    public InterviewFeedbackResponse addFeedback(Long interviewId, InterviewFeedbackRequest request, UserPrincipal principal) {
        Interview interview = findInterview(interviewId);
        jobService.verifyOwnership(interview.getApplication().getJob(), principal);

        if (feedbackRepository.existsByInterviewIdAndReviewerId(interviewId, principal.getId())) {
            throw new DuplicateResourceException("You have already submitted feedback for this interview");
        }

        User reviewer = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        InterviewFeedback feedback = new InterviewFeedback();
        feedback.setInterview(interview);
        feedback.setReviewer(reviewer);
        feedback.setTechnicalScore(request.technicalScore());
        feedback.setCommunicationScore(request.communicationScore());
        feedback.setProblemSolvingScore(request.problemSolvingScore());
        feedback.setOverallRating(request.overallRating());
        feedback.setStrengths(request.strengths());
        feedback.setConcerns(request.concerns());
        feedback.setRecommendation(request.recommendation());
        feedback.setComments(request.comments());

        feedback = feedbackRepository.save(feedback);
        return mapper.toFeedbackResponse(feedback);
    }

    private Interview findInterview(Long id) {
        return interviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with id: " + id));
    }
}
