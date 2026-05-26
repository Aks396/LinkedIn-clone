CREATE TABLE IF NOT EXISTS jobs (
    id BINARY(16) NOT NULL,
    recruiter_id BINARY(16) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    company_name VARCHAR(150) NOT NULL,
    location VARCHAR(150) NOT NULL,
    salary_range VARCHAR(100) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_jobs_recruiter ON jobs(recruiter_id);
CREATE INDEX idx_jobs_created ON jobs(created_at DESC);

CREATE TABLE IF NOT EXISTS job_applications (
    id BINARY(16) NOT NULL,
    job_id BINARY(16) NOT NULL,
    applicant_id BINARY(16) NOT NULL,
    resume_url VARCHAR(512) NOT NULL,
    ats_score DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    status VARCHAR(50) NOT NULL DEFAULT 'APPLIED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_job_applications_pair UNIQUE KEY (job_id, applicant_id),
    CONSTRAINT fk_applications_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_applications_job ON job_applications(job_id);
CREATE INDEX idx_applications_job_ats ON job_applications(job_id, ats_score DESC);
CREATE INDEX idx_applications_applicant ON job_applications(applicant_id);
