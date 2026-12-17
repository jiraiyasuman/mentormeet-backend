package com.__on_1_mentor_meet_labmetrix_internships_backend.entity;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;

@Entity
// The unique (session_id, author_role) index is managed by the SQL migration.
@Table(name = "session_feedback", schema = "public")
public class SessionFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false, updatable = false)
    private MentorSession session;

    @Enumerated(EnumType.STRING)
    @Column(name = "author_role", nullable = false, length = 20, updatable = false)
    private Role authorRole;

    @Column(nullable = false)
    private Integer rating;

    @Column(nullable = false, length = 1000)
    private String comments;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected SessionFeedback() {}

    public SessionFeedback(MentorSession session, Role authorRole,
                           Integer rating, String comments) {
        this.session = session;
        this.authorRole = authorRole;
        this.rating = rating;
        this.comments = comments;
    }

    @PrePersist
    private void initializeCreatedAt() {
        if (createdAt == null) createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public MentorSession getSession() { return session; }
    public Role getAuthorRole() { return authorRole; }
    public Integer getRating() { return rating; }
    public String getComments() { return comments; }
    public Instant getCreatedAt() { return createdAt; }
}
