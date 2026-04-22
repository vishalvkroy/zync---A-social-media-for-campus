package com.zync.api.v1;

import com.zync.dto.PersonalizedFeedDTO;
import com.zync.service.PersonalizedFeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/feed")
@RequiredArgsConstructor
public class FeedV1Controller {

    private final PersonalizedFeedService personalizedFeedService;

    @GetMapping
    public ResponseEntity<PersonalizedFeedDTO> feed(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(personalizedFeedService.getFeed(user.getUsername(), page, size));
    }
}
