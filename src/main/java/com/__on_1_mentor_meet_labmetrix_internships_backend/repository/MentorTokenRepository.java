package com.__on_1_mentor_meet_labmetrix_internships_backend.repository;

import java.util.*;
import java.time.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Repository;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.MentorPasswordResetToken;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

@Repository
public interface MentorTokenRepository extends JpaRepository<MentorPasswordResetToken, Integer> {
    MentorPasswordResetToken findByToken(String token);
    Optional<MentorPasswordResetToken> findByMentorUser_Id(UUID userId);
    List<MentorPasswordResetToken> findByExpiryDateTimeBefore(LocalDateTime cutoff, Pageable pageable);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM MentorPasswordResetToken t WHERE t.token = :token")
    Optional<MentorPasswordResetToken> findByTokenForUpdate(@Param("token") String token);
}
