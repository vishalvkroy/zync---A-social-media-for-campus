package com.zync.repository;

import com.zync.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByBranchAndYear(String branch, Integer year);

    @Query("SELECT u FROM User u WHERE LOWER(u.name) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(u.branch) LIKE LOWER(CONCAT('%',:q,'%'))")
    List<User> searchUsers(@Param("q") String query);

    @Query("SELECT u FROM User u WHERE LOWER(u.name) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(u.branch) LIKE LOWER(CONCAT('%',:q,'%'))")
    org.springframework.data.domain.Page<User> searchUsersFullText(
            @Param("q") String q, org.springframework.data.domain.Pageable pageable);
}
