package com.ats.repository;

import com.ats.entity.Interview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByApplicationIdOrderByScheduledAtAsc(Long applicationId);
    Page<Interview> findByApplicationCandidateIdOrderByScheduledAtAsc(Long candidateId, Pageable pageable);
    Page<Interview> findByApplicationJobRecruiterIdOrderByScheduledAtAsc(Long recruiterId, Pageable pageable);
    long countByApplicationCandidateIdAndScheduledAtAfter(Long candidateId, LocalDateTime now);
    long countByApplicationJobRecruiterIdAndScheduledAtAfter(Long recruiterId, LocalDateTime now);
    long countByScheduledAtAfter(LocalDateTime now);
}
