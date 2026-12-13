package com.__on_1_mentor_meet_labmetrix_internships_backend.repository;

import java.util.*;
import java.time.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Repository;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.MentorSession;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

@Repository
public interface MentorSessionRepository extends JpaRepository<MentorSession, UUID> {
    Optional<MentorSession> findByRoomId(UUID roomId);
    Page<MentorSession> findByMentor_Id(UUID mentorId, Pageable pageable);
    Page<MentorSession> findByStudent_Id(UUID studentId, Pageable pageable);
    boolean existsByMentor_IdAndStatusIn(UUID mentorId, Collection<SessionStatus> statuses);
    boolean existsByStudent_IdAndStatusIn(UUID studentId, Collection<SessionStatus> statuses);
    List<MentorSession> findByStatusAndRingingDeadlineBefore(SessionStatus status, Instant cutoff, Pageable pageable);
    List<MentorSession> findByStatusAndScheduledStartBefore(SessionStatus status, Instant cutoff, Pageable pageable);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM MentorSession s WHERE s.id = :id")
    Optional<MentorSession> findByIdForUpdate(@Param("id") UUID id);
}
