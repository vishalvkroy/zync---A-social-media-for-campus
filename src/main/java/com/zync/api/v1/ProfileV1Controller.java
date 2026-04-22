package com.zync.api.v1;

import com.zync.dto.ProfileDTO;
import com.zync.dto.UpdateProfileRequest;
import com.zync.dto.UploadProfileMediaRequest;
import com.zync.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profiles")
@RequiredArgsConstructor
public class ProfileV1Controller {

    private final ProfileService profileService;

    @GetMapping("/me")
    public ResponseEntity<ProfileDTO> me(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(profileService.getMyProfile(user.getUsername()));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ProfileDTO> get(@PathVariable Long userId) {
        return ResponseEntity.ok(profileService.getProfile(userId));
    }

    @PutMapping("/me")
    public ResponseEntity<ProfileDTO> update(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody UpdateProfileRequest req
    ) {
        return ResponseEntity.ok(profileService.updateMyProfile(user.getUsername(), req));
    }

    @PostMapping("/me/media")
    public ResponseEntity<ProfileDTO> uploadMedia(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody UploadProfileMediaRequest req
    ) {
        return ResponseEntity.ok(profileService.addProfileMedia(user.getUsername(), req));
    }
}
