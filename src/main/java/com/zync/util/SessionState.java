package com.zync.util;

import com.zync.dto.UserDTO;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

/**
 * Holds the authenticated user's token and profile for the current session.
 * Single instance shared across all JavaFX controllers via Spring injection.
 */
@Component
@Getter @Setter
public class SessionState {

    private String token;
    private UserDTO currentUser;

    public boolean isLoggedIn() {
        return token != null && !token.isBlank();
    }

    public String bearerToken() {
        return "Bearer " + token;
    }

    public void clear() {
        token = null;
        currentUser = null;
    }
}
