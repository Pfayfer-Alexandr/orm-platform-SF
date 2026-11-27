package com.ormplatform.web;

import com.ormplatform.entity.Profile;
import com.ormplatform.service.ProfileService;
import com.ormplatform.web.dto.ProfileDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")

public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<ProfileDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(profileService.getById(id)));
    }

    @GetMapping("/users/{userId}")
    @Transactional(readOnly = true)
    public ResponseEntity<ProfileDto> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(toDto(profileService.getByUser(userId)));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<ProfileDto> create(@RequestBody ProfileCreateRequest request) {
        Profile profile = profileService.createProfile(
                request.getUserId(), request.getBio(), request.getAvatarUrl(), request.getPhone());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(profile));
    }

    private ProfileDto toDto(Profile profile) {
        ProfileDto dto = new ProfileDto();
        dto.setId(profile.getId());
        dto.setUserId(profile.getUser().getId());
        dto.setBio(profile.getBio());
        dto.setAvatarUrl(profile.getAvatarUrl());
        dto.setPhone(profile.getPhone());
        return dto;
    }

    public static class ProfileCreateRequest {
        private Long userId;
        private String bio;
        private String avatarUrl;
        private String phone;
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getBio() { return bio; }
        public void setBio(String bio) { this.bio = bio; }
        public String getAvatarUrl() { return avatarUrl; }
        public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }
}
