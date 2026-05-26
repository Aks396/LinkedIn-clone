package com.linkedin.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobApplicationDTO implements Serializable {
    private String id;
    private String jobId;
    private String applicantId;
    private String resumeUrl;
    private BigDecimal atsScore;
    private String status;
    private LocalDateTime createdAt;
}
