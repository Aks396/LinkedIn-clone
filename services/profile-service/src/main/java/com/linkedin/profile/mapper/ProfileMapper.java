package com.linkedin.profile.mapper;

import com.linkedin.common.dto.EducationDTO;
import com.linkedin.common.dto.ExperienceDTO;
import com.linkedin.common.dto.ProfileDTO;
import com.linkedin.profile.model.Education;
import com.linkedin.profile.model.Experience;
import com.linkedin.profile.model.Profile;

import java.util.Collections;
import java.util.stream.Collectors;

public class ProfileMapper {

    public static ProfileDTO toDTO(Profile profile) {
        if (profile == null) {
            return null;
        }

        return ProfileDTO.builder()
                .id(profile.getId().toString())
                .headline(profile.getHeadline())
                .summary(profile.getSummary())
                .avatarUrl(profile.getAvatarUrl())
                .bannerUrl(profile.getBannerUrl())
                .resumeUrl(profile.getResumeUrl())
                .experiences(profile.getExperiences() != null ? 
                        profile.getExperiences().stream().map(ProfileMapper::toExperienceDTO).collect(Collectors.toList()) : 
                        Collections.emptyList())
                .educations(profile.getEducations() != null ? 
                        profile.getEducations().stream().map(ProfileMapper::toEducationDTO).collect(Collectors.toList()) : 
                        Collections.emptyList())
                .build();
    }

    public static ExperienceDTO toExperienceDTO(Experience exp) {
        if (exp == null) {
            return null;
        }
        return ExperienceDTO.builder()
                .id(exp.getId().toString())
                .companyName(exp.getCompanyName())
                .title(exp.getTitle())
                .location(exp.getLocation())
                .startDate(exp.getStartDate())
                .endDate(exp.getEndDate())
                .description(exp.getDescription())
                .build();
    }

    public static EducationDTO toEducationDTO(Education edu) {
        if (edu == null) {
            return null;
        }
        return EducationDTO.builder()
                .id(edu.getId().toString())
                .schoolName(edu.getSchoolName())
                .degree(edu.getDegree())
                .fieldOfStudy(edu.getFieldOfStudy())
                .startDate(edu.getStartDate())
                .endDate(edu.getEndDate())
                .build();
    }
}
