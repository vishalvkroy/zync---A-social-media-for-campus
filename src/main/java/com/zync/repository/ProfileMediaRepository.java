package com.zync.repository;

import com.zync.model.ProfileMedia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProfileMediaRepository extends JpaRepository<ProfileMedia, Long> {
    List<ProfileMedia> findByProfileIdOrderByCreatedAtDesc(Long profileId);
}
