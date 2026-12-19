-- =====================================================================
-- SmartHire: AI-Powered Job Recommendation & Recruitment Platform
-- MySQL 8 Database Schema & Sample Reference Data
-- =====================================================================

CREATE DATABASE IF NOT EXISTS smarthire_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smarthire_db;

-- ---------------------------------------------------------------------
-- 1. Users Table (Authentication & RBAC)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('STUDENT', 'RECRUITER', 'ADMIN'))
) ENGINE=InnoDB;

CREATE INDEX idx_users_role ON users(role);

-- ---------------------------------------------------------------------
-- 2. Skills Table (Normalized Technical Skills Catalog)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS skills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    skill_name VARCHAR(80) NOT NULL,
    CONSTRAINT uk_skills_name UNIQUE (skill_name)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 3. Student Profiles Table (1:1 with users)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS student_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    college VARCHAR(180),
    degree VARCHAR(100),
    branch VARCHAR(120),
    graduation_year INT,
    cgpa DOUBLE,
    location VARCHAR(120),
    preferred_roles VARCHAR(255),
    experience_years DOUBLE DEFAULT 0.0,
    bio TEXT,
    resume_path VARCHAR(500),
    CONSTRAINT uk_student_user UNIQUE (user_id),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_student_cgpa CHECK (cgpa IS NULL OR (cgpa >= 0.0 AND cgpa <= 10.0))
) ENGINE=InnoDB;

CREATE INDEX idx_student_location ON student_profiles(location);

-- ---------------------------------------------------------------------
-- 4. Student Skills Junction Table (M:N between student_profiles & skills)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS student_skills (
    student_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    PRIMARY KEY (student_id, skill_id),
    CONSTRAINT fk_ss_student FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_ss_skill FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 5. Recruiter Profiles Table (1:1 with users)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS recruiter_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    company_name VARCHAR(160) NOT NULL,
    company_description TEXT,
    website VARCHAR(255),
    location VARCHAR(120),
    CONSTRAINT uk_recruiter_user UNIQUE (user_id),
    CONSTRAINT fk_recruiter_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_recruiter_company ON recruiter_profiles(company_name);

-- ---------------------------------------------------------------------
-- 6. Jobs Table (N:1 with recruiter_profiles)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS jobs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recruiter_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    company_name VARCHAR(160) NOT NULL,
    description TEXT NOT NULL,
    required_skills VARCHAR(500) NOT NULL,
    location VARCHAR(120) NOT NULL,
    job_type VARCHAR(50) NOT NULL,
    salary_range VARCHAR(80),
    experience_required VARCHAR(80),
    application_deadline DATE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_job_recruiter FOREIGN KEY (recruiter_id) REFERENCES recruiter_profiles(id) ON DELETE RESTRICT,
    CONSTRAINT chk_job_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'CLOSED'))
) ENGINE=InnoDB;

CREATE INDEX idx_jobs_status ON jobs(status);
CREATE INDEX idx_jobs_location ON jobs(location);
CREATE INDEX idx_jobs_type ON jobs(job_type);
CREATE INDEX idx_jobs_created_at ON jobs(created_at DESC);

-- ---------------------------------------------------------------------
-- 7. Applications Table (Prevent duplicate applications per student/job)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    application_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    application_status VARCHAR(25) NOT NULL DEFAULT 'APPLIED',
    match_score DOUBLE DEFAULT 0.0,
    CONSTRAINT uk_application_student_job UNIQUE (student_id, job_id),
    CONSTRAINT fk_app_student FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_app_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    CONSTRAINT chk_app_status CHECK (application_status IN ('APPLIED', 'UNDER_REVIEW', 'SHORTLISTED', 'REJECTED', 'SELECTED'))
) ENGINE=InnoDB;

CREATE INDEX idx_app_status ON applications(application_status);
CREATE INDEX idx_app_match_score ON applications(match_score DESC);

-- ---------------------------------------------------------------------
-- 8. Saved Jobs Table (Bookmarks)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS saved_jobs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    saved_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_saved_student_job UNIQUE (student_id, job_id),
    CONSTRAINT fk_saved_student FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_saved_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 9. Recommendation History Table
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS recommendation_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    match_score DOUBLE NOT NULL,
    recommendation_reason VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rec_hist_student FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_rec_hist_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_rec_hist_student ON recommendation_history(student_id, created_at DESC);

-- ---------------------------------------------------------------------
-- Sample Skills Seed Data (Optional reference data)
-- Note: Full demo users, profiles, jobs, and applications are seeded
-- automatically on startup by DataInitializer.java with BCrypt hashing.
-- ---------------------------------------------------------------------
INSERT IGNORE INTO skills (skill_name) VALUES
('Java'), ('Spring Boot'), ('SQL'), ('MySQL'), ('Python'),
('Machine Learning'), ('Scikit-learn'), ('Pandas'), ('NumPy'),
('HTML'), ('CSS'), ('JavaScript'), ('Bootstrap'), ('REST API'),
('Git'), ('Data Structures'), ('Algorithms'), ('Hibernate'),
('Thymeleaf'), ('Flask'), ('NLP'), ('Statistics');
