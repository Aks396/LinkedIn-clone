package com.linkedin.job.service.impl;

import com.linkedin.common.dto.CreateJobDTO;
import com.linkedin.common.dto.JobApplicationDTO;
import com.linkedin.common.dto.JobDTO;
import com.linkedin.job.mapper.JobMapper;
import com.linkedin.job.model.Job;
import com.linkedin.job.model.JobApplication;
import com.linkedin.job.repository.JobApplicationRepository;
import com.linkedin.job.repository.JobRepository;
import com.linkedin.job.service.JobService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public JobServiceImpl(JobRepository jobRepository,
                          JobApplicationRepository jobApplicationRepository,
                          KafkaTemplate<String, Object> kafkaTemplate) {
        this.jobRepository = jobRepository;
        this.jobApplicationRepository = jobApplicationRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    @Transactional
    public JobDTO postJob(String recruiterId, CreateJobDTO createJobDTO) {
        Job job = Job.builder()
                .recruiterId(UUID.fromString(recruiterId))
                .title(createJobDTO.getTitle())
                .description(createJobDTO.getDescription())
                .companyName(createJobDTO.getCompanyName())
                .location(createJobDTO.getLocation())
                .salaryRange(createJobDTO.getSalaryRange())
                .build();

        Job saved = jobRepository.save(job);
        JobDTO dto = JobMapper.toDTO(saved);

        // Publish to Kafka for search indexer or matching suggestions
        sendKafkaEvent("job-posted", saved);

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobDTO> searchJobs(String query, String location, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        String q = (query != null && !query.trim().isEmpty()) ? query : null;
        String loc = (location != null && !location.trim().isEmpty()) ? location : null;
        
        return jobRepository.searchJobs(q, loc, pageable)
                .getContent()
                .stream()
                .map(JobMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public JobDTO getJob(String jobId) {
        Job job = jobRepository.findById(UUID.fromString(jobId))
                .orElseThrow(() -> new IllegalArgumentException("Job post not found"));
        return JobMapper.toDTO(job);
    }

    @Override
    @Transactional
    public JobApplicationDTO applyToJob(String applicantId, String jobId, String resumeUrl) {
        UUID jobUUID = UUID.fromString(jobId);
        UUID applicantUUID = UUID.fromString(applicantId);

        Job job = jobRepository.findById(jobUUID)
                .orElseThrow(() -> new IllegalArgumentException("Job post not found"));

        if (jobApplicationRepository.findByJobIdAndApplicantId(jobUUID, applicantUUID).isPresent()) {
            throw new IllegalArgumentException("You have already applied to this job!");
        }

        // Mock ATS scoring: simulate AI parser evaluation between 60.00 and 99.00
        double randomScore = 60.0 + (Math.random() * 39.0);
        BigDecimal atsScore = BigDecimal.valueOf(randomScore).setScale(2, BigDecimal.ROUND_HALF_UP);

        JobApplication application = JobApplication.builder()
                .job(job)
                .applicantId(applicantUUID)
                .resumeUrl(resumeUrl)
                .atsScore(atsScore)
                .status("APPLIED")
                .build();

        JobApplication saved = jobApplicationRepository.save(application);
        JobApplicationDTO dto = JobMapper.toDTO(saved);

        // Publish event to Kafka
        sendKafkaApplicationEvent("job-applied", saved);

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobApplicationDTO> getApplicationsForJob(String recruiterId, String jobId, int page, int size) {
        UUID jobUUID = UUID.fromString(jobId);
        Job job = jobRepository.findById(jobUUID)
                .orElseThrow(() -> new IllegalArgumentException("Job post not found"));

        // Enforce recruiter access check
        if (!job.getRecruiterId().toString().equals(recruiterId)) {
            throw new IllegalStateException("Only the recruiter of this job can view applications.");
        }

        Pageable pageable = PageRequest.of(page, size);
        return jobApplicationRepository.findAllByJobIdOrderByAtsScoreDesc(jobUUID, pageable)
                .getContent()
                .stream()
                .map(JobMapper::toDTO)
                .collect(Collectors.toList());
    }

    private void sendKafkaEvent(String eventType, Job job) {
        try {
            JobEvent event = new JobEvent(
                    eventType,
                    job.getId().toString(),
                    job.getRecruiterId().toString(),
                    job.getTitle(),
                    LocalDateTime.now().toString()
            );
            kafkaTemplate.send("job-topic", job.getRecruiterId().toString(), event);
        } catch (Exception ex) {
            log.error("Failed to publish job event to Kafka: {}", ex.getMessage());
        }
    }

    private void sendKafkaApplicationEvent(String eventType, JobApplication app) {
        try {
            JobApplicationEvent event = new JobApplicationEvent(
                    eventType,
                    app.getId().toString(),
                    app.getJob().getId().toString(),
                    app.getApplicantId().toString(),
                    app.getAtsScore().toString(),
                    LocalDateTime.now().toString()
            );
            kafkaTemplate.send("job-applications-topic", app.getJob().getId().toString(), event);
        } catch (Exception ex) {
            log.error("Failed to publish job application event to Kafka: {}", ex.getMessage());
        }
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    public static class JobEvent implements Serializable {
        private String eventType;
        private String jobId;
        private String recruiterId;
        private String title;
        private String timestamp;
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    public static class JobApplicationEvent implements Serializable {
        private String eventType;
        private String applicationId;
        private String jobId;
        private String applicantId;
        private String atsScore;
        private String timestamp;
    }
}
