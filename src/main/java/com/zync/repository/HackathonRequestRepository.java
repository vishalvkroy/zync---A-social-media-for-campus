package com.zync.repository;

import com.zync.model.HackathonRequest;
import com.zync.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HackathonRequestRepository extends JpaRepository<HackathonRequest, Long> {
    Page<HackathonRequest> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
    List<HackathonRequest> findByOwnerOrderByCreatedAtDesc(User owner);

    @Query("SELECT h FROM HackathonRequest h WHERE h.status = 'OPEN' AND " +
           "LOWER(h.requiredSkills) LIKE LOWER(CONCAT('%',:skill,'%'))")
    List<HackathonRequest> findByRequiredSkill(@Param("skill") String skill);
}
