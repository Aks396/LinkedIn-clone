package com.linkedin.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExperienceDTO implements Serializable {
    private String id;
    private String companyName;
    private String title;
    private String location;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
}
