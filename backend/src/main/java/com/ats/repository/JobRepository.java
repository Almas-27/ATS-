package com.ats.repository;

import com.ats.entity.Job;
import com.ats.entity.enums.EmploymentType;
import com.ats.entity.enums.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobRepository extends JpaRepository<Job, Long> {

    Page<Job> findByRecruiterId(Long recruiterId, Pageable pageable);

    long countByStatus(JobStatus status);

    long countByRecruiterId(Long recruiterId);

    long countByRecruiterIdAndStatus(Long recruiterId, JobStatus status);

    @Query("""
        SELECT DISTINCT j FROM Job j
        LEFT JOIN j.requiredSkills rs
        LEFT JOIN rs.skill s
        WHERE (:status IS NULL OR j.status = :status)
          AND (:employmentType IS NULL OR j.employmentType = :employmentType)
          AND (:title IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :title, '%')))
          AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
          AND (:skill IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :skill, '%')))
        """)
    Page<Job> searchJobs(
        @Param("title") String title,
        @Param("location") String location,
        @Param("skill") String skill,
        @Param("employmentType") EmploymentType employmentType,
        @Param("status") JobStatus status,
        Pageable pageable
    );
}
