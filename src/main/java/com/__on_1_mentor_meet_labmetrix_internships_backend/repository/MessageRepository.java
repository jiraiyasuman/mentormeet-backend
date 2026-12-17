package com.__on_1_mentor_meet_labmetrix_internships_backend.repository;

import java.util.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.Message;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;

@Repository
public interface MessageRepository extends JpaRepository<Message,String> {
    Optional<Message> findBySessionIdAndSenderRoleAndSenderIdAndClientMsgId(
        UUID sessionId, Role role, UUID senderId, UUID clientMsgId);
    List<Message> findBySessionIdOrderBySequenceDesc(UUID sessionId, Pageable pageable);
    List<Message> findBySessionIdAndSequenceLessThanOrderBySequenceDesc(UUID sessionId, long sequence, Pageable pageable);
    List<Message> findBySessionIdAndSequenceGreaterThanOrderBySequenceAsc(UUID sessionId, long sequence, Pageable pageable);
    long countBySessionId(UUID sessionId);
    Optional<Message> findFirstBySessionIdOrderBySequenceDesc(UUID sessionId);
    @Query("select coalesce(max(m.sequence),0) from Message m where m.sessionId=:sessionId")
    long lastSequence(@Param("sessionId") UUID sessionId);
}
