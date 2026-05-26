package com.linkedin.profile.service.impl;

import com.linkedin.common.dto.EducationDTO;
import com.linkedin.common.dto.ExperienceDTO;
import com.linkedin.common.dto.ProfileDTO;
import com.linkedin.profile.mapper.ProfileMapper;
import com.linkedin.profile.model.Education;
import com.linkedin.profile.model.Experience;
import com.linkedin.profile.model.Profile;
import com.linkedin.profile.repository.ProfileRepository;
import com.linkedin.profile.service.ProfileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;

    @Value("${storage.upload-dir}")
    private String uploadDir;

    public ProfileServiceImpl(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Override
    @Transactional
    public ProfileDTO getProfile(String userId) {
        UUID uId = UUID.fromString(userId);
        Profile profile = profileRepository.findById(uId)
                .orElseGet(() -> {
                    // Automatically initialize profile if it doesn't exist
                    Profile newProfile = Profile.builder()
                            .id(uId)
                            .headline("LinkedIn Member")
                            .summary("")
                            .build();
                    return profileRepository.save(newProfile);
                });
        return ProfileMapper.toDTO(profile);
    }

    @Override
    @Transactional
    public ProfileDTO updateProfile(String userId, ProfileDTO profileDTO) {
        UUID uId = UUID.fromString(userId);
        Profile profile = profileRepository.findById(uId)
                .orElseGet(() -> Profile.builder().id(uId).build());

        profile.setHeadline(profileDTO.getHeadline());
        profile.setSummary(profileDTO.getSummary());
        if (profileDTO.getAvatarUrl() != null) {
            profile.setAvatarUrl(profileDTO.getAvatarUrl());
        }
        if (profileDTO.getBannerUrl() != null) {
            profile.setBannerUrl(profileDTO.getBannerUrl());
        }

        Profile saved = profileRepository.save(profile);
        return ProfileMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public ProfileDTO uploadResume(String userId, String filename, byte[] content) throws Exception {
        UUID uId = UUID.fromString(userId);
        Profile profile = profileRepository.findById(uId)
                .orElseThrow(() -> new IllegalArgumentException("Profile not found"));

        Path directoryPath = Paths.get(uploadDir);
        if (!Files.exists(directoryPath)) {
            Files.createDirectories(directoryPath);
        }

        String savedFilename = userId + "_" + System.currentTimeMillis() + "_" + filename;
        Path filePath = directoryPath.resolve(savedFilename);
        Files.write(filePath, content);

        profile.setResumeUrl(filePath.toAbsolutePath().toString());
        Profile saved = profileRepository.save(profile);
        return ProfileMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public ProfileDTO addExperience(String userId, ExperienceDTO experienceDTO) {
        UUID uId = UUID.fromString(userId);
        Profile profile = profileRepository.findById(uId)
                .orElseThrow(() -> new IllegalArgumentException("Profile not found"));

        Experience experience = Experience.builder()
                .id(UUID.randomUUID())
                .profile(profile)
                .companyName(experienceDTO.getCompanyName())
                .title(experienceDTO.getTitle())
                .location(experienceDTO.getLocation())
                .startDate(experienceDTO.getStartDate())
                .endDate(experienceDTO.getEndDate())
                .description(experienceDTO.getDescription())
                .build();

        profile.getExperiences().add(experience);
        Profile saved = profileRepository.save(profile);
        return ProfileMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public ProfileDTO addEducation(String userId, EducationDTO educationDTO) {
        UUID uId = UUID.fromString(userId);
        Profile profile = profileRepository.findById(uId)
                .orElseThrow(() -> new IllegalArgumentException("Profile not found"));

        Education education = Education.builder()
                .id(UUID.randomUUID())
                .profile(profile)
                .schoolName(educationDTO.getSchoolName())
                .degree(educationDTO.getDegree())
                .fieldOfStudy(educationDTO.getFieldOfStudy())
                .startDate(educationDTO.getStartDate())
                .endDate(educationDTO.getEndDate())
                .build();

        profile.getEducations().add(education);
        Profile saved = profileRepository.save(profile);
        return ProfileMapper.toDTO(saved);
    }
}
