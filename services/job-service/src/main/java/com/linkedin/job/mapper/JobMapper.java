package com.linkedin.job.mapper;

import com.linkedin.common.dto.JobApplicationDTO;
import com.linkedin.common.dto.JobDTO;
import com.linkedin.job.model.Job;
import com.linkedin.job.model.JobApplication;

public class JobMapper {

    public static JobDTO toDTO(Job job) {
        if (job == null) {
            return null;
        }
        return JobDTO.builder()
                .id(job.getId().toString())
                .recruiterId(job.getRecruiterId().toString())
                .title(job.getTitle())
                .description(job.getDescription())
                .companyName(job.getCompanyName())
                .location(job.getLocation())
                .salaryRange(job.getSalaryRange())
                .createdAt(job.getCreatedAt())
                .build();
    }

    public static JobApplicationDTO toDTO(JobApplication app) {
        if (app == null) {
            return null;
        }
        return JobApplicationDTO.builder()
                .id(app.getId().toString())
                .jobId(app.getJob().getId().toString())
                .applicantId(app.getApplicantId().toString())
                .resumeUrl(app.getResumeUrl())
                .atsScore(app.getAtsScore())
                .status(app.getStatus())
                .createdAt(app.getCreatedAt())
                .build();
    }
}
