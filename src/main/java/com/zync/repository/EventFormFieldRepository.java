package com.zync.repository;

import com.zync.model.EventFormField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventFormFieldRepository extends JpaRepository<EventFormField, Long> {
    List<EventFormField> findByFormIdOrderByOrderIndexAsc(Long formId);
    void deleteByFormId(Long formId);
}
