package com.zync.api.v1;

import com.zync.dto.EventApplicationDTO;
import com.zync.dto.EventApplicationReviewRequest;
import com.zync.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventWorkflowV1Controller {

    private final EventService eventService;

    @PatchMapping("/{id}/applications/{applicationId}/status")
    public ResponseEntity<EventApplicationDTO> updateStatus(
            @PathVariable Long id,
            @PathVariable Long applicationId,
            @Valid @RequestBody EventApplicationReviewRequest req,
            @AuthenticationPrincipal UserDetails user
    ) {
        return ResponseEntity.ok(eventService.reviewApplication(id, applicationId, req, user.getUsername()));
    }
}
