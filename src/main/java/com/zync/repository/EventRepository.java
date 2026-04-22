package com.zync.repository;

import com.zync.model.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    Page<Event> findByOrderByEventDateAsc(Pageable pageable);
    List<Event> findByEventTypeOrderByEventDateAsc(String eventType);

    @Query("SELECT e FROM Event e WHERE LOWER(e.eventType) LIKE LOWER(:branch) " +
           "OR LOWER(e.title) LIKE LOWER(CONCAT('%',:branch,'%')) " +
           "ORDER BY e.eventDate ASC")
    Page<Event> findRelevantByBranch(@Param("branch") String branch, Pageable pageable);

    @Query("SELECT e FROM Event e WHERE LOWER(e.title) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(e.description) LIKE LOWER(CONCAT('%',:q,'%')) ORDER BY e.eventDate ASC")
    Page<Event> searchEventsFullText(@Param("q") String q, Pageable pageable);
}
