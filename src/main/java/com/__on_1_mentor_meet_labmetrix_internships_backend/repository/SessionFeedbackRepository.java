package com.__on_1_mentor_meet_labmetrix_internships_backend.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.FeedbackEligibleSessionDto;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.SessionFeedback;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.MentorshipStatus;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.SessionStatus;

@Repository
public interface SessionFeedbackRepository
        extends JpaRepository<SessionFeedback, UUID> {

    boolean existsBySession_IdAndAuthorRole(
            UUID sessionId,
            Role authorRole
    );

    List<SessionFeedback>
        findAllBySession_IdOrderByCreatedAtAsc(
            UUID sessionId
        );

    @Query("""
        SELECT NEW com.__on_1_mentor_meet_labmetrix_internships_backend.dto.FeedbackEligibleSessionDto(
            s.id,
            CASE WHEN :isMentor = true
                THEN st.fullName
                ELSE mu.fullName
            END,
            s.scheduledStart,
            s.endedAt,
            'ENDED'
        )
        FROM MentorSession s
        JOIN s.mentor mu
        JOIN s.student st
        WHERE s.status = :ended
          AND (
                (:isMentor = true AND mu.id = :userId)
                OR
                (:isMentor = false AND st.id = :userId)
          )
          AND EXISTS (
                SELECT link.id
                FROM Mentorship link
                WHERE link.mentor = mu
                  AND link.student = st
                  AND link.status = :active
          )
          AND NOT EXISTS (
                SELECT f.id
                FROM SessionFeedback f
                WHERE f.session = s
                  AND f.authorRole = :role
          )
        ORDER BY s.endedAt DESC, s.id
        """)
    List<FeedbackEligibleSessionDto> findEligibleSessions(
            @Param("userId") UUID userId,
            @Param("isMentor") boolean isMentor,
            @Param("role") Role role,
            @Param("ended") SessionStatus ended,
            @Param("active") MentorshipStatus active,
            Pageable pageable
    );
}