package com.__on_1_mentor_meet_labmetrix_internships_backend.repository;


import java.util.*;
import java.time.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Repository;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.StudentUser;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

@Repository
public interface StudentUserRepository extends JpaRepository<StudentUser, UUID> {
    Optional<StudentUser> findByUsername(String username);
    Optional<StudentUser> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    @Query("SELECT u.username FROM StudentUser u")
    List<String> findAllUsernames();
    Page<StudentUser> findByStatus(UserStatus status, Pageable pageable);
}
