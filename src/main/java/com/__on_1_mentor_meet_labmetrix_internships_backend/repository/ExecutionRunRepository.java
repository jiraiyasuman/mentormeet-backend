package com.__on_1_mentor_meet_labmetrix_internships_backend.repository;

import java.util.*;
import java.time.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Repository;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.ExecutionRun;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

@Repository
public interface ExecutionRunRepository extends JpaRepository<ExecutionRun, UUID> {
    Page<ExecutionRun> findBySession_IdOrderByCreatedAtDesc(UUID sessionId, Pageable pageable);
    Page<ExecutionRun> findByRequestedByMentor_Id(UUID mentorId, Pageable pageable);
    Page<ExecutionRun> findByRequestedByStudent_Id(UUID studentId, Pageable pageable);
    List<ExecutionRun> findByStatusOrderByCreatedAtAsc(RunStatus status, Pageable pageable);
    long countBySession_IdAndStatus(UUID sessionId, RunStatus status);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM ExecutionRun r WHERE r.id = :id")
    Optional<ExecutionRun> findByIdForUpdate(@Param("id") UUID id);
}
