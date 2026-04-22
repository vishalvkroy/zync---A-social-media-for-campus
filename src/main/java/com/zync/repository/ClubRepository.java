package com.zync.repository;

import com.zync.model.Club;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClubRepository extends JpaRepository<Club, Long> {
    List<Club> findAllByOrderByMemberCountDesc();
    List<Club> findByCategoryOrderByMemberCountDesc(String category);
}
