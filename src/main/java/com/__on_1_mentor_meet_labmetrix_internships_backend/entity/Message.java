package com.__on_1_mentor_meet_labmetrix_internships_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;

/** A durable session chat message in Supabase PostgreSQL. */
@Entity
@Table(schema="public", name="session_messages", uniqueConstraints={
    @UniqueConstraint(name="uq_chat_sequence", columnNames={"session_id","sequence"}),
    @UniqueConstraint(name="uq_chat_retry", columnNames={"session_id","sender_role","sender_id","client_msg_id"})
})
public class Message {
    @Id @GeneratedValue(strategy=GenerationType.UUID)
    @Column(length=64, nullable=false, updatable=false)
    private String id;
    @Column(name="session_id", nullable=false, updatable=false)
    private UUID sessionId;
    @Column(name="sender_id", nullable=false, updatable=false)
    private UUID senderId;
    @Enumerated(EnumType.STRING)
    @Column(name="sender_role", nullable=false, length=20, updatable=false)
    private Role senderRole;
    @Column(name="client_msg_id", nullable=false, updatable=false)
    private UUID clientMsgId;
    @Column(nullable=false, updatable=false)
    private long sequence;
    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20, updatable=false)
    private MessageType type;
    @Enumerated(EnumType.STRING)
    @Column(length=20, updatable=false)
    private CodeLanguage language;
    @Column(nullable=false, columnDefinition="text", updatable=false)
    private String content;
    @Column(name="created_at", nullable=false, updatable=false)
    private Instant createdAt;

    protected Message() {}
    public Message(UUID sessionId, UUID senderId, Role senderRole, UUID clientMsgId,
                   long sequence, MessageType type, CodeLanguage language, String content, Instant createdAt) {
        this.sessionId=sessionId; this.senderId=senderId; this.senderRole=senderRole;
        this.clientMsgId=clientMsgId; this.sequence=sequence; this.type=type;
        this.language=language; this.content=content; this.createdAt=createdAt;
    }
    public String getId(){return id;}
    public UUID getSessionId(){return sessionId;}
    public UUID getSenderId(){return senderId;}
    public Role getSenderRole(){return senderRole;}
    public UUID getClientMsgId(){return clientMsgId;}
    public long getSequence(){return sequence;}
    public MessageType getType(){return type;}
    public CodeLanguage getLanguage(){return language;}
    public String getContent(){return content;}
    public Instant getCreatedAt(){return createdAt;}
    @Override public String toString(){return "Message[redacted]";}
}
