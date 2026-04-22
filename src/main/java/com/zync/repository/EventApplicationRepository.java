package com.zync.repository;

import com.zync.model.EventApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EventApplicationRepository extends JpaRepository<EventApplication, Long> {
    boolean existsByEventIdAndApplicantId(Long eventId, Long applicantId);
    Optional<EventApplication> findByEventIdAndApplicantId(Long eventId, Long applicantId);
    Page<EventApplication> findByEventIdOrderBySubmittedAtDesc(Long eventId, Pageable pageable);
    Page<EventApplication> findByEventIdAndStatusOrderBySubmittedAtDesc(Long eventId, String status, Pageable pageable);
}
