package com.linkedin.job.repository;

import com.linkedin.job.model.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, UUID> {
    Page<JobApplication> findAllByJobIdOrderByAtsScoreDesc(UUID jobId, Pageable pageable);
    Page<JobApplication> findAllByApplicantIdOrderByCreatedAtDesc(UUID applicantId, Pageable pageable);
    Optional<JobApplication> findByJobIdAndApplicantId(UUID jobId, UUID applicantId);
}
