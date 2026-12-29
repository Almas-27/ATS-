package com.ats.repository;

import com.ats.entity.Application;
import com.ats.entity.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByJobIdAndCandidateId(Long jobId, Long candidateId);
    Page<Application> findByCandidateId(Long candidateId, Pageable pageable);
    Page<Application> findByJobId(Long jobId, Pageable pageable);
    Page<Application> findByJobRecruiterId(Long recruiterId, Pageable pageable);
    Page<Application> findByJobRecruiterIdAndStatus(Long recruiterId, ApplicationStatus status, Pageable pageable);
    Page<Application> findByStatus(ApplicationStatus status, Pageable pageable);

    long countByStatus(ApplicationStatus status);
    long countByCandidateId(Long candidateId);
    long countByCandidateIdAndStatus(Long candidateId, ApplicationStatus status);
    long countByJobId(Long jobId);
    long countByJobRecruiterId(Long recruiterId);
    long countByJobRecruiterIdAndStatus(Long recruiterId, ApplicationStatus status);
}
