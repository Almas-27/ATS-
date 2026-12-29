-- ============================================================================
-- Smart Recruitment & Applicant Tracking System (ATS)
-- MySQL 8.0+ Relational Database Schema
-- ============================================================================

CREATE DATABASE IF NOT EXISTS ats_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE ats_db;

-- 1. USERS (Single source of truth for authentication & RBAC)
CREATE TABLE IF NOT EXISTS users (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    email           VARCHAR(180) NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(120) NOT NULL,
    role            ENUM('ADMIN', 'RECRUITER', 'CANDIDATE') NOT NULL,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_role (role)
) ENGINE=InnoDB;

-- 2. CANDIDATES (1:1 extension of users)
CREATE TABLE IF NOT EXISTS candidates (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    phone               VARCHAR(30),
    location            VARCHAR(120),
    headline            VARCHAR(180),
    years_of_experience INT NOT NULL DEFAULT 0,
    summary             TEXT,
    linkedin_url        VARCHAR(255),
    portfolio_url       VARCHAR(255),
    updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_candidates_user UNIQUE (user_id),
    CONSTRAINT fk_candidates_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 3. RECRUITERS (1:1 extension of users)
CREATE TABLE IF NOT EXISTS recruiters (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    company_name    VARCHAR(150) NOT NULL,
    department      VARCHAR(120),
    designation     VARCHAR(120),
    phone           VARCHAR(30),
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_recruiters_user UNIQUE (user_id),
    CONSTRAINT fk_recruiters_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 4. SKILLS (Normalized lookup table for M:N relations & deterministic skill matching)
CREATE TABLE IF NOT EXISTS skills (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(80) NOT NULL,
    CONSTRAINT uk_skills_name UNIQUE (name)
) ENGINE=InnoDB;

-- 5. JOBS (N:1 with recruiters)
CREATE TABLE IF NOT EXISTS jobs (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    recruiter_id    BIGINT NOT NULL,
    title           VARCHAR(160) NOT NULL,
    description     TEXT NOT NULL,
    location        VARCHAR(120) NOT NULL,
    employment_type ENUM('FULL_TIME', 'PART_TIME', 'CONTRACT', 'INTERNSHIP', 'REMOTE') NOT NULL,
    min_experience  INT NOT NULL DEFAULT 0,
    max_experience  INT,
    salary_min      DECIMAL(12, 2),
    salary_max      DECIMAL(12, 2),
    status          ENUM('OPEN', 'CLOSED', 'DRAFT') NOT NULL DEFAULT 'OPEN',
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_jobs_recruiter FOREIGN KEY (recruiter_id) REFERENCES recruiters (id) ON DELETE CASCADE,
    INDEX idx_jobs_status (status),
    INDEX idx_jobs_employment_type (employment_type),
    INDEX idx_jobs_location (location),
    INDEX idx_jobs_title (title)
) ENGINE=InnoDB;

-- 6. CANDIDATE_SKILLS (M:N join between candidates & skills)
CREATE TABLE IF NOT EXISTS candidate_skills (
    candidate_id      BIGINT NOT NULL,
    skill_id          BIGINT NOT NULL,
    proficiency_level ENUM('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT') NOT NULL DEFAULT 'INTERMEDIATE',
    PRIMARY KEY (candidate_id, skill_id),
    CONSTRAINT fk_cs_candidate FOREIGN KEY (candidate_id) REFERENCES candidates (id) ON DELETE CASCADE,
    CONSTRAINT fk_cs_skill FOREIGN KEY (skill_id) REFERENCES skills (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 7. JOB_SKILLS (M:N join between jobs & skills with transparent match weight)
CREATE TABLE IF NOT EXISTS job_skills (
    job_id      BIGINT NOT NULL,
    skill_id    BIGINT NOT NULL,
    required    BOOLEAN NOT NULL DEFAULT TRUE,
    weight      INT NOT NULL DEFAULT 1,
    PRIMARY KEY (job_id, skill_id),
    CONSTRAINT fk_js_job FOREIGN KEY (job_id) REFERENCES jobs (id) ON DELETE CASCADE,
    CONSTRAINT fk_js_skill FOREIGN KEY (skill_id) REFERENCES skills (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 8. RESUMES (N:1 with candidates; PDF stored on disk, metadata in DB)
CREATE TABLE IF NOT EXISTS resumes (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    candidate_id    BIGINT NOT NULL,
    file_name       VARCHAR(255) NOT NULL,
    stored_path     VARCHAR(500) NOT NULL,
    content_type    VARCHAR(100) NOT NULL,
    file_size_bytes BIGINT NOT NULL,
    extracted_text  LONGTEXT,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    uploaded_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_resumes_candidate FOREIGN KEY (candidate_id) REFERENCES candidates (id) ON DELETE CASCADE,
    INDEX idx_resumes_candidate_active (candidate_id, is_active)
) ENGINE=InnoDB;

-- 9. APPLICATIONS (Unique per job+candidate prevents duplicate applications)
CREATE TABLE IF NOT EXISTS applications (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id            BIGINT NOT NULL,
    candidate_id      BIGINT NOT NULL,
    resume_id         BIGINT,
    status            ENUM('APPLIED', 'SHORTLISTED', 'INTERVIEW_SCHEDULED', 'SELECTED', 'REJECTED') NOT NULL DEFAULT 'APPLIED',
    match_score       DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    match_explanation TEXT,
    cover_letter      TEXT,
    applied_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_applications_job_candidate UNIQUE (job_id, candidate_id),
    CONSTRAINT fk_applications_job FOREIGN KEY (job_id) REFERENCES jobs (id) ON DELETE CASCADE,
    CONSTRAINT fk_applications_candidate FOREIGN KEY (candidate_id) REFERENCES candidates (id) ON DELETE CASCADE,
    CONSTRAINT fk_applications_resume FOREIGN KEY (resume_id) REFERENCES resumes (id) ON DELETE SET NULL,
    INDEX idx_applications_status_date (status, applied_at)
) ENGINE=InnoDB;

-- 10. APPLICATION_STATUS_HISTORY (Audit log for every workflow transition)
CREATE TABLE IF NOT EXISTS application_status_history (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id      BIGINT NOT NULL,
    from_status         ENUM('APPLIED', 'SHORTLISTED', 'INTERVIEW_SCHEDULED', 'SELECTED', 'REJECTED'),
    to_status           ENUM('APPLIED', 'SHORTLISTED', 'INTERVIEW_SCHEDULED', 'SELECTED', 'REJECTED') NOT NULL,
    changed_by_user_id  BIGINT NOT NULL,
    remarks             TEXT,
    changed_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_application FOREIGN KEY (application_id) REFERENCES applications (id) ON DELETE CASCADE,
    CONSTRAINT fk_history_user FOREIGN KEY (changed_by_user_id) REFERENCES users (id) ON DELETE RESTRICT,
    INDEX idx_history_app_date (application_id, changed_at)
) ENGINE=InnoDB;

-- 11. INTERVIEWS (N:1 with applications)
CREATE TABLE IF NOT EXISTS interviews (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id        BIGINT NOT NULL,
    round_name            VARCHAR(100) NOT NULL,
    scheduled_at          DATETIME NOT NULL,
    duration_minutes      INT NOT NULL DEFAULT 60,
    mode                  ENUM('VIDEO', 'IN_PERSON', 'PHONE') NOT NULL,
    meeting_link          VARCHAR(500),
    location              VARCHAR(255),
    interviewer_name      VARCHAR(120) NOT NULL,
    interviewer_email     VARCHAR(180) NOT NULL,
    result                ENUM('PENDING', 'PASSED', 'FAILED', 'NO_SHOW') NOT NULL DEFAULT 'PENDING',
    scheduled_by_user_id  BIGINT NOT NULL,
    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_interviews_application FOREIGN KEY (application_id) REFERENCES applications (id) ON DELETE CASCADE,
    CONSTRAINT fk_interviews_scheduler FOREIGN KEY (scheduled_by_user_id) REFERENCES users (id) ON DELETE RESTRICT,
    INDEX idx_interviews_scheduled_at (scheduled_at)
) ENGINE=InnoDB;

-- 12. INTERVIEW_FEEDBACK (N:1 with interviews; unique per interview+reviewer)
CREATE TABLE IF NOT EXISTS interview_feedback (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    interview_id            BIGINT NOT NULL,
    reviewer_user_id        BIGINT NOT NULL,
    technical_score         TINYINT NOT NULL,
    communication_score     TINYINT NOT NULL,
    problem_solving_score   TINYINT NOT NULL,
    overall_rating          TINYINT NOT NULL,
    strengths               TEXT,
    concerns                TEXT,
    recommendation          ENUM('STRONG_HIRE', 'HIRE', 'HOLD', 'NO_HIRE') NOT NULL,
    comments                TEXT,
    submitted_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_feedback_interview_reviewer UNIQUE (interview_id, reviewer_user_id),
    CONSTRAINT fk_feedback_interview FOREIGN KEY (interview_id) REFERENCES interviews (id) ON DELETE CASCADE,
    CONSTRAINT fk_feedback_reviewer FOREIGN KEY (reviewer_user_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB;
