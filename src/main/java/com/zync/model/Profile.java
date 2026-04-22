package com.zync.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 160)
    private String headline;

    @Builder.Default
    @Column(nullable = false, length = 20)
    private String profileVisibility = "PUBLIC";

    @Builder.Default
    @Column(nullable = false)
    private Boolean discoverable = true;

    @Builder.Default
    @Column(nullable = false, length = 20)
    private String messagePermission = "EVERYONE";

    @Builder.Default
    @Column(nullable = false)
    private Integer profileCompleteness = 0;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
