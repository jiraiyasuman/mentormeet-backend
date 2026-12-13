package com.__on_1_mentor_meet_labmetrix_internships_backend.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.CodeDocument;

@Repository
public interface CodeDocumentRepository
        extends JpaRepository<CodeDocument, UUID> {

    Optional<CodeDocument> findBySession_Id(UUID sessionId);

}
