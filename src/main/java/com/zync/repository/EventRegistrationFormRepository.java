package com.zync.repository;

import com.zync.model.EventRegistrationForm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EventRegistrationFormRepository extends JpaRepository<EventRegistrationForm, Long> {
    Optional<EventRegistrationForm> findByEventId(Long eventId);
}
