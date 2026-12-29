package com.ats.service;

import com.ats.dto.application.ApplicationCreateRequest;
import com.ats.dto.application.ApplicationResponse;
import com.ats.dto.application.ApplicationStatusUpdateRequest;
import com.ats.dto.application.MatchResultDTO;
import com.ats.entity.*;
import com.ats.entity.enums.ApplicationStatus;
import com.ats.entity.enums.JobStatus;
import com.ats.entity.enums.Role;
import com.ats.exception.DuplicateResourceException;
import com.ats.exception.InvalidStatusTransitionException;
import com.ats.mapper.AtsMapper;
import com.ats.repository.*;
import com.ats.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock private ApplicationRepository applicationRepository;
    @Mock private ApplicationStatusHistoryRepository historyRepository;
    @Mock private CandidateService candidateService;
    @Mock private JobService jobService;
    @Mock private ResumeRepository resumeRepository;
    @Mock private UserRepository userRepository;
    @Mock private SkillMatchService skillMatchService;

    private ApplicationService applicationService;

    @BeforeEach
    void setUp() {
        applicationService = new ApplicationService(
                applicationRepository,
                historyRepository,
                candidateService,
                jobService,
                resumeRepository,
                userRepository,
                skillMatchService,
                new AtsMapper()
        );
    }

    @Test
    void applyPreventsDuplicateApplications() {
        User user = createUser(1L, "cand@test.com", Role.CANDIDATE);
        UserPrincipal principal = new UserPrincipal(user);
        Candidate candidate = createCandidate(10L, user);
        Job job = createJob(20L, JobStatus.OPEN, createUser(2L, "rec@test.com", Role.RECRUITER));

        when(candidateService.findByUserId(1L)).thenReturn(candidate);
        when(jobService.findJob(20L)).thenReturn(job);
        when(applicationRepository.existsByJobIdAndCandidateId(20L, 10L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> applicationService.apply(new ApplicationCreateRequest(20L, null, "Hello"), principal));

        verify(applicationRepository, never()).save(any());
    }

    @Test
    void applySavesMatchScoreAndInitialHistory() {
        User user = createUser(1L, "cand@test.com", Role.CANDIDATE);
        UserPrincipal principal = new UserPrincipal(user);
        Candidate candidate = createCandidate(10L, user);
        Job job = createJob(20L, JobStatus.OPEN, createUser(2L, "rec@test.com", Role.RECRUITER));

        when(candidateService.findByUserId(1L)).thenReturn(candidate);
        when(jobService.findJob(20L)).thenReturn(job);
        when(applicationRepository.existsByJobIdAndCandidateId(20L, 10L)).thenReturn(false);
        when(resumeRepository.findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(10L)).thenReturn(Optional.empty());
        when(skillMatchService.calculateMatch(job, candidate, null)).thenReturn(
                new MatchResultDTO(new BigDecimal("75.00"), 3, 4, List.of("java"), List.of("docker"), List.of(), "75% match")
        );
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> {
            Application a = inv.getArgument(0);
            a.setId(99L);
            return a;
        });
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        ApplicationResponse response = applicationService.apply(
                new ApplicationCreateRequest(20L, null, "Excited to apply!"), principal
        );

        assertEquals(ApplicationStatus.APPLIED, response.status());
        assertEquals(new BigDecimal("75.00"), response.matchScore());
        verify(historyRepository, times(1)).save(any(ApplicationStatusHistory.class));
    }

    @Test
    void updateStatusRejectsIllegalTransition() {
        User recUser = createUser(2L, "rec@test.com", Role.RECRUITER);
        UserPrincipal recPrincipal = new UserPrincipal(recUser);
        Candidate candidate = createCandidate(10L, createUser(1L, "cand@test.com", Role.CANDIDATE));
        Job job = createJob(20L, JobStatus.OPEN, recUser);

        Application app = new Application();
        app.setId(50L);
        app.setJob(job);
        app.setCandidate(candidate);
        app.setStatus(ApplicationStatus.REJECTED);

        when(applicationRepository.findById(50L)).thenReturn(Optional.of(app));

        assertThrows(InvalidStatusTransitionException.class,
                () -> applicationService.updateStatus(
                        50L,
                        new ApplicationStatusUpdateRequest(ApplicationStatus.SELECTED, "Undo?"),
                        recPrincipal
                ));
    }

    private User createUser(Long id, String email, Role role) {
        User u = new User();
        u.setId(id);
        u.setEmail(email);
        u.setFullName("Test User " + id);
        u.setRole(role);
        u.setActive(true);
        return u;
    }

    private Candidate createCandidate(Long id, User user) {
        Candidate c = new Candidate();
        c.setId(id);
        c.setUser(user);
        return c;
    }

    private Job createJob(Long id, JobStatus status, User recUser) {
        Recruiter r = new Recruiter();
        r.setId(30L);
        r.setUser(recUser);
        r.setCompanyName("Acme Corp");

        Job j = new Job();
        j.setId(id);
        j.setRecruiter(r);
        j.setTitle("Java Developer");
        j.setLocation("Remote");
        j.setStatus(status);
        return j;
    }
}
