package com.linkedin.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobDTO implements Serializable {
    private String id;
    private String recruiterId;
    private String title;
    private String description;
    private String companyName;
    private String location;
    private String salaryRange;
    private LocalDateTime createdAt;
}
