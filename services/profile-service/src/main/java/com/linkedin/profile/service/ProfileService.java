package com.linkedin.profile.service;

import com.linkedin.common.dto.EducationDTO;
import com.linkedin.common.dto.ExperienceDTO;
import com.linkedin.common.dto.ProfileDTO;

public interface ProfileService {
    ProfileDTO getProfile(String userId);
    ProfileDTO updateProfile(String userId, ProfileDTO profileDTO);
    ProfileDTO uploadResume(String userId, String filename, byte[] content) throws Exception;
    ProfileDTO addExperience(String userId, ExperienceDTO experienceDTO);
    ProfileDTO addEducation(String userId, EducationDTO educationDTO);
}
