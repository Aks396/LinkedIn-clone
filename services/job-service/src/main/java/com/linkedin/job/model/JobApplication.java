package com.linkedin.job.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "job_applications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobApplication {

    @Id
    @Column(name = "id", length = 16, unique = true, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(name = "applicant_id", length = 16, nullable = false)
    private UUID applicantId;

    @Column(name = "resume_url", nullable = false, length = 512)
    private String resumeUrl;

    @Column(name = "ats_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal atsScore;

    @Column(name = "status", nullable = false, length = 50)
    private String status; // APPLIED, SCREENED, INTERVIEWING, OFFERED, REJECTED

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        if (this.status == null) {
            this.status = "APPLIED";
        }
        if (this.atsScore == null) {
            this.atsScore = BigDecimal.ZERO;
        }
        this.createdAt = LocalDateTime.now();
    }
}
