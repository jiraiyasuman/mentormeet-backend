package com.__on_1_mentor_meet_labmetrix_internships_backend.repository;


import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.Message;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MessageRepository
        extends MongoRepository<Message, String> {

    Optional<Message>
        findBySessionIdAndSenderRoleAndSenderIdAndClientMsgId(
            UUID sessionId,
            Role senderRole,
            UUID senderId,
            UUID clientMsgId
        );

    List<Message> findBySessionIdOrderBySequenceDesc(
        UUID sessionId,
        Pageable pageable
    );

    List<Message>
        findBySessionIdAndSequenceLessThanOrderBySequenceDesc(
            UUID sessionId,
            long sequence,
            Pageable pageable
        );

    List<Message>
        findBySessionIdAndSequenceGreaterThanOrderBySequenceAsc(
            UUID sessionId,
            long sequence,
            Pageable pageable
        );

    long countBySessionId(UUID sessionId);

    Optional<Message>
        findFirstBySessionIdOrderBySequenceDesc(
            UUID sessionId
        );
}
