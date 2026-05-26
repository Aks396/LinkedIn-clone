package com.linkedin.profile.controller;

import com.linkedin.common.dto.EducationDTO;
import com.linkedin.common.dto.ExperienceDTO;
import com.linkedin.common.dto.ProfileDTO;
import com.linkedin.profile.service.ProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/profiles")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/me")
    public ResponseEntity<ProfileDTO> getMyProfile(@RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(profileService.getProfile(userId));
    }

    @PutMapping("/me")
    public ResponseEntity<ProfileDTO> updateMyProfile(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody ProfileDTO profileDTO) {
        return ResponseEntity.ok(profileService.updateProfile(userId, profileDTO));
    }

    @PostMapping("/me/resume")
    public ResponseEntity<ProfileDTO> uploadResume(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam("file") MultipartFile file) throws Exception {
        return ResponseEntity.ok(profileService.uploadResume(userId, file.getOriginalFilename(), file.getBytes()));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ProfileDTO> getProfileById(@PathVariable("userId") String userId) {
        return ResponseEntity.ok(profileService.getProfile(userId));
    }

    @PostMapping("/me/experiences")
    public ResponseEntity<ProfileDTO> addExperience(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody ExperienceDTO experienceDTO) {
        return ResponseEntity.ok(profileService.addExperience(userId, experienceDTO));
    }

    @PostMapping("/me/educations")
    public ResponseEntity<ProfileDTO> addEducation(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody EducationDTO educationDTO) {
        return ResponseEntity.ok(profileService.addEducation(userId, educationDTO));
    }
}
