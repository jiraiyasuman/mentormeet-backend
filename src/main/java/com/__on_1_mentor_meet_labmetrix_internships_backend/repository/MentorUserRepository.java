package com.__on_1_mentor_meet_labmetrix_internships_backend.repository;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.MentorUser;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.UserStatus;

@Repository
public interface MentorUserRepository extends JpaRepository<MentorUser, UUID> {
    Optional<MentorUser> findByUsername(String username);
    Optional<MentorUser> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    @Query("SELECT u.username FROM MentorUser u")
    List<String> findAllUsernames();
    Page<MentorUser> findByStatus(UserStatus status, Pageable pageable);
}