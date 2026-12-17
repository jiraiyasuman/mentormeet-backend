package com.__on_1_mentor_meet_labmetrix_internships_backend.service;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.MessageRepository;

/** Only call after holding the corresponding sessions row's PESSIMISTIC_WRITE lock. */
@Service
public class MessageSequenceService {
    private final MessageRepository repository;
    public MessageSequenceService(MessageRepository repository){this.repository=repository;}
    @Transactional(propagation=Propagation.MANDATORY)
    public long getNextSequence(UUID sessionId){
        return Math.addExact(repository.lastSequence(sessionId),1L);
    }
}
