package com.zync.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "profile_media")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    private Profile profile;

    @Column(nullable = false, length = 20)
    private String mediaType;

    @Column(nullable = false, length = 500)
    private String originalUrl;

    @Column(length = 500)
    private String transformedUrl;

    @Column(length = 500)
    private String thumbnailUrl;

    @Column(length = 120)
    private String mimeType;

    private Long sizeBytes;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
