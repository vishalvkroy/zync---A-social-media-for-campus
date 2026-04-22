package com.zync.service;

import com.zync.dto.ProfileDTO;
import com.zync.dto.UpdateProfileRequest;
import com.zync.dto.UploadProfileMediaRequest;
import com.zync.model.Profile;
import com.zync.model.ProfileMedia;
import com.zync.model.User;
import com.zync.repository.ProfileMediaRepository;
import com.zync.repository.ProfileRepository;
import com.zync.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final ProfileMediaRepository profileMediaRepository;

    public ProfileDTO getProfile(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        Profile profile = ensureProfile(user);
        return toDTO(user, profile);
    }

    public ProfileDTO getMyProfile(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        Profile profile = ensureProfile(user);
        return toDTO(user, profile);
    }

    @Transactional
    public ProfileDTO updateMyProfile(String email, UpdateProfileRequest req) {
        User user = userRepository.findByEmail(email).orElseThrow();
        Profile profile = ensureProfile(user);

        if (req.getBio() != null) user.setBio(req.getBio().trim());
        if (req.getBranch() != null) user.setBranch(req.getBranch().trim());
        if (req.getYear() != null) user.setYear(req.getYear());
        if (req.getGithubUrl() != null) user.setGithubUrl(req.getGithubUrl().trim());
        if (req.getLinkedinUrl() != null) user.setLinkedinUrl(req.getLinkedinUrl().trim());
        if (req.getSkills() != null) {
            user.getSkills().clear();
            user.getSkills().addAll(req.getSkills().stream().map(String::trim).filter(s -> !s.isBlank()).toList());
        }

        if (req.getHeadline() != null) profile.setHeadline(req.getHeadline().trim());
        if (req.getProfileVisibility() != null) profile.setProfileVisibility(req.getProfileVisibility());
        if (req.getDiscoverable() != null) profile.setDiscoverable(req.getDiscoverable());
        if (req.getMessagePermission() != null) profile.setMessagePermission(req.getMessagePermission());

        profile.setProfileCompleteness(calculateCompleteness(user, profile));

        userRepository.save(user);
        profileRepository.save(profile);
        return toDTO(user, profile);
    }

    @Transactional
    public ProfileDTO addProfileMedia(String email, UploadProfileMediaRequest req) {
        User user = userRepository.findByEmail(email).orElseThrow();
        Profile profile = ensureProfile(user);

        ProfileMedia media = ProfileMedia.builder()
                .profile(profile)
                .mediaType(req.getMediaType().trim().toUpperCase())
                .originalUrl(req.getOriginalUrl().trim())
                .transformedUrl(trim(req.getTransformedUrl()))
                .thumbnailUrl(trim(req.getThumbnailUrl()))
                .mimeType(req.getMimeType().trim())
                .sizeBytes(req.getSizeBytes())
                .build();

        profileMediaRepository.save(media);

        if ("AVATAR".equalsIgnoreCase(media.getMediaType())) {
            user.setAvatarUrl(media.getTransformedUrl() != null ? media.getTransformedUrl() : media.getOriginalUrl());
            userRepository.save(user);
        }

        profile.setProfileCompleteness(calculateCompleteness(user, profile));
        profileRepository.save(profile);

        return toDTO(user, profile);
    }

    private Profile ensureProfile(User user) {
        return profileRepository.findByUserId(user.getId())
                .orElseGet(() -> profileRepository.save(Profile.builder().user(user).build()));
    }

    private int calculateCompleteness(User user, Profile profile) {
        int score = 0;
        if (hasText(user.getBio())) score += 20;
        if (hasText(profile.getHeadline())) score += 15;
        if (hasText(user.getBranch())) score += 10;
        if (user.getYear() != null) score += 10;
        if (user.getAvatarUrl() != null && !user.getAvatarUrl().isBlank()) score += 15;
        if (user.getSkills() != null && !user.getSkills().isEmpty()) score += 15;
        if (hasText(user.getGithubUrl()) || hasText(user.getLinkedinUrl())) score += 15;
        return Math.min(score, 100);
    }

    private ProfileDTO toDTO(User user, Profile profile) {
        List<ProfileMedia> media = profileMediaRepository.findByProfileIdOrderByCreatedAtDesc(profile.getId());
        String bannerUrl = media.stream()
                .filter(m -> "BANNER".equalsIgnoreCase(m.getMediaType()))
                .map(m -> m.getTransformedUrl() != null ? m.getTransformedUrl() : m.getOriginalUrl())
                .findFirst()
                .orElse(null);

        return ProfileDTO.builder()
                .userId(user.getId())
                .name(user.getName())
                .branch(user.getBranch())
                .year(user.getYear())
                .bio(user.getBio())
                .headline(profile.getHeadline())
                .reputation(user.getReputation())
                .profileCompleteness(profile.getProfileCompleteness())
                .profileVisibility(profile.getProfileVisibility())
                .discoverable(profile.getDiscoverable())
                .messagePermission(profile.getMessagePermission())
                .avatarUrl(user.getAvatarUrl())
                .bannerUrl(bannerUrl)
                .skills(user.getSkills())
                .githubUrl(user.getGithubUrl())
                .linkedinUrl(user.getLinkedinUrl())
                .build();
    }

    private boolean hasText(String v) {
        return v != null && !v.isBlank();
    }

    private String trim(String v) {
        return v == null ? null : v.trim();
    }
}
