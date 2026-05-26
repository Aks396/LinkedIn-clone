package com.linkedin.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileDTO implements Serializable {
    private String id;
    private String headline;
    private String summary;
    private String avatarUrl;
    private String bannerUrl;
    private String resumeUrl;
    private List<ExperienceDTO> experiences;
    private List<EducationDTO> educations;
}
