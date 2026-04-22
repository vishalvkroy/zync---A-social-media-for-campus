package com.zync.service;

import com.zync.dto.UserDTO;
import com.zync.model.User;
import com.zync.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserDTO getProfile(Long id) {
        return AuthService.toDTO(userRepository.findById(id).orElseThrow());
    }

    public UserDTO getMyProfile(String email) {
        return AuthService.toDTO(userRepository.findByEmail(email).orElseThrow());
    }

    public UserDTO updateProfile(String email, UserDTO updates) {
        User user = userRepository.findByEmail(email).orElseThrow();
        if (updates.getBio() != null)         user.setBio(updates.getBio());
        if (updates.getBranch() != null)      user.setBranch(updates.getBranch());
        if (updates.getYear() != null)        user.setYear(updates.getYear());
        if (updates.getGithubUrl() != null)   user.setGithubUrl(updates.getGithubUrl());
        if (updates.getLinkedinUrl() != null) user.setLinkedinUrl(updates.getLinkedinUrl());
        if (updates.getLookingFor() != null)  user.setLookingFor(updates.getLookingFor());
        if (updates.getAvatarUrl() != null)   user.setAvatarUrl(updates.getAvatarUrl());
        if (updates.getSkills() != null) {
            user.getSkills().clear();
            user.getSkills().addAll(updates.getSkills());
        }
        return AuthService.toDTO(userRepository.save(user));
    }

    public List<UserDTO> searchUsers(String query) {
        return userRepository.searchUsers(query)
                .stream().map(AuthService::toDTO).toList();
    }

    public List<UserDTO> getUsersByBranchAndYear(String branch, Integer year) {
        return userRepository.findByBranchAndYear(branch, year)
                .stream().map(AuthService::toDTO).toList();
    }

    public List<UserDTO> getLeaderboard() {
        return userRepository.findAll().stream()
                .sorted((a, b) -> b.getReputation() - a.getReputation())
                .limit(20)
                .map(AuthService::toDTO)
                .toList();
    }
}
