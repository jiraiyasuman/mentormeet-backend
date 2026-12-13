package com.__on_1_mentor_meet_labmetrix_internships_backend.repository;

import java.util.*;
import java.time.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Repository;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.StudentPasswordResetToken;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

@Repository
public interface StudentTokenRepository extends JpaRepository<StudentPasswordResetToken, Integer> {
    StudentPasswordResetToken findByToken(String token);
    Optional<StudentPasswordResetToken> findByStudentUser_Id(UUID userId);
    List<StudentPasswordResetToken> findByExpiryDateTimeBefore(LocalDateTime cutoff, Pageable pageable);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM StudentPasswordResetToken t WHERE t.token = :token")
    Optional<StudentPasswordResetToken> findByTokenForUpdate(@Param("token") String token);
}

