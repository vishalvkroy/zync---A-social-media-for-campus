package com.zync.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "events")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String eventType;
    private String location;
    private LocalDateTime eventDate;

    @Builder.Default
    @Column(nullable = false, length = 20)
    private String registrationMode = "JOIN";

    @Builder.Default
    private Integer rsvpCount = 0;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
