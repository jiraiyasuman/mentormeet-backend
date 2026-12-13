package com.__on_1_mentor_meet_labmetrix_internships_backend.repository;

import java.util.*;
import java.time.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Repository;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.Mentorship;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

@Repository
public interface MentorshipRepository extends JpaRepository<Mentorship, UUID> {
    Optional<Mentorship> findByStudent_IdAndMentor_Id(UUID studentId, UUID mentorId);
    boolean existsByStudent_IdAndMentor_Id(UUID studentId, UUID mentorId);
    boolean existsByStudent_IdAndMentor_IdAndStatus(UUID studentId, UUID mentorId, MentorshipStatus status);
    List<Mentorship> findByStudent_Id(UUID studentId);
    List<Mentorship> findByMentor_Id(UUID mentorId);
    Page<Mentorship> findByStudent_IdAndStatus(UUID studentId, MentorshipStatus status, Pageable pageable);
    Page<Mentorship> findByMentor_IdAndStatus(UUID mentorId, MentorshipStatus status, Pageable pageable);
}
