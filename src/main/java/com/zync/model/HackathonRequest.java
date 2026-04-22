package com.zync.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "hackathon_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HackathonRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String hackathonName;
    private String requiredSkills;
    private String duration;

    @Builder.Default
    private Integer slotsAvailable = 2;

    @Builder.Default
    private String status = "OPEN";

    @CreationTimestamp
    private LocalDateTime createdAt;
}
