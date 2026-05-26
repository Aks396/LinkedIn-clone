package com.linkedin.job.service;

import com.linkedin.common.dto.CreateJobDTO;
import com.linkedin.common.dto.JobApplicationDTO;
import com.linkedin.common.dto.JobDTO;

import java.util.List;

public interface JobService {
    JobDTO postJob(String recruiterId, CreateJobDTO createJobDTO);
    List<JobDTO> searchJobs(String query, String location, int page, int size);
    JobDTO getJob(String jobId);
    JobApplicationDTO applyToJob(String applicantId, String jobId, String resumeUrl);
    List<JobApplicationDTO> getApplicationsForJob(String recruiterId, String jobId, int page, int size);
}
