package com.linkedin.job.controller;

import com.linkedin.common.dto.CreateJobDTO;
import com.linkedin.common.dto.JobApplicationDTO;
import com.linkedin.common.dto.JobDTO;
import com.linkedin.job.service.JobService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping
    public ResponseEntity<JobDTO> postJob(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody CreateJobDTO createJobDTO) {
        return ResponseEntity.ok(jobService.postJob(userId, createJobDTO));
    }

    @GetMapping
    public ResponseEntity<List<JobDTO>> searchJobs(
            @RequestParam(value = "query", required = false) String query,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(jobService.searchJobs(query, location, page, size));
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<JobDTO> getJob(@PathVariable("jobId") String jobId) {
        return ResponseEntity.ok(jobService.getJob(jobId));
    }

    @PostMapping("/{jobId}/apply")
    public ResponseEntity<JobApplicationDTO> apply(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable("jobId") String jobId,
            @RequestBody ApplyRequest payload) {
        return ResponseEntity.ok(jobService.applyToJob(userId, jobId, payload.getResumeUrl()));
    }

    @GetMapping("/{jobId}/applications")
    public ResponseEntity<List<JobApplicationDTO>> getApplications(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable("jobId") String jobId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(jobService.getApplicationsForJob(userId, jobId, page, size));
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApplyRequest {
        private String resumeUrl;
    }
}
