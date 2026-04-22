package com.zync.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "event_form_fields")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventFormField {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_id", nullable = false)
    private EventRegistrationForm form;

    @Column(name = "field_key", nullable = false, length = 80)
    private String fieldKey;

    @Column(nullable = false, length = 120)
    private String label;

    @Column(name = "field_type", nullable = false, length = 20)
    private String fieldType;

    @Builder.Default
    private Boolean required = false;

    @Column(columnDefinition = "TEXT")
    private String optionsJson;

    private Integer maxLength;

    @Column(columnDefinition = "TEXT")
    private String fileRulesJson;

    @Builder.Default
    private Integer orderIndex = 0;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
