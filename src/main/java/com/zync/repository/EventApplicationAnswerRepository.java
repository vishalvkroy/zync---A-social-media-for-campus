package com.zync.repository;

import com.zync.model.EventApplicationAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventApplicationAnswerRepository extends JpaRepository<EventApplicationAnswer, Long> {
    List<EventApplicationAnswer> findByApplicationId(Long applicationId);
}
