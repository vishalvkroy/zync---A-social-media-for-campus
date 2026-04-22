package com.zync.service;

import com.zync.dto.*;
import com.zync.model.*;
import com.zync.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HackathonService {

    private final HackathonRequestRepository hackathonRepo;
    private final UserRepository userRepository;

    public Page<HackathonRequestDTO> getOpenRequests(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return hackathonRepo.findByStatusOrderByCreatedAtDesc("OPEN", pageable)
                .map(this::toDTO);
    }

    public HackathonRequestDTO createRequest(CreateHackathonRequest req, String email) {
        User owner = userRepository.findByEmail(email).orElseThrow();
        HackathonRequest hr = HackathonRequest.builder()
                .owner(owner)
                .title(req.getTitle())
                .description(req.getDescription())
                .hackathonName(req.getHackathonName())
                .requiredSkills(req.getRequiredSkills())
                .duration(req.getDuration())
                .slotsAvailable(req.getSlotsAvailable() != null ? req.getSlotsAvailable() : 2)
                .build();
        return toDTO(hackathonRepo.save(hr));
    }

    public List<HackathonRequestDTO> findBySkill(String skill) {
        return hackathonRepo.findByRequiredSkill(skill)
                .stream().map(this::toDTO).toList();
    }

    public HackathonRequestDTO closeRequest(Long id, String email) {
        HackathonRequest hr = hackathonRepo.findById(id).orElseThrow();
        if (!hr.getOwner().getEmail().equals(email)) throw new SecurityException("Not your request");
        hr.setStatus("CLOSED");
        return toDTO(hackathonRepo.save(hr));
    }

    private HackathonRequestDTO toDTO(HackathonRequest h) {
        return HackathonRequestDTO.builder()
                .id(h.getId())
                .owner(AuthService.toDTO(h.getOwner()))
                .title(h.getTitle())
                .description(h.getDescription())
                .hackathonName(h.getHackathonName())
                .requiredSkills(h.getRequiredSkills())
                .duration(h.getDuration())
                .slotsAvailable(h.getSlotsAvailable())
                .status(h.getStatus())
                .createdAt(h.getCreatedAt())
                .build();
    }
}
