package com.zync.service;

import com.zync.dto.*;
import com.zync.model.User;
import com.zync.repository.UserRepository;
import com.zync.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authManager;

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already in use");
        }

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .branch(req.getBranch())
                .year(req.getYear())
                .build();

        user = userRepository.save(user);
        String token = jwtUtil.generateToken(user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .user(toDTO(user))
                .build();
    }

    public AuthResponse login(LoginRequest req) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));

        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String token = jwtUtil.generateToken(user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .user(toDTO(user))
                .build();
    }

    public static UserDTO toDTO(User u) {
        return UserDTO.builder()
                .id(u.getId())
                .name(u.getName())
                .email(u.getEmail())
                .branch(u.getBranch())
                .year(u.getYear())
                .bio(u.getBio())
                .avatarUrl(u.getAvatarUrl())
                .githubUrl(u.getGithubUrl())
                .linkedinUrl(u.getLinkedinUrl())
                .lookingFor(u.getLookingFor())
                .reputation(u.getReputation())
                .skills(u.getSkills())
                .createdAt(u.getCreatedAt())
                .build();
    }
}
