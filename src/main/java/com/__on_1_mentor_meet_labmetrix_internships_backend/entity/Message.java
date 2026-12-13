package com.__on_1_mentor_meet_labmetrix_internships_backend.entity;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;

import org.springframework.data.mongodb.core.mapping.Document;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.CodeLanguage;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.MessageType;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;

import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;

@Document(collection = "messages")
@CompoundIndexes({

    @CompoundIndex(
        name = "uq_message_retry",
        def = "{'sessionId':1,'senderRole':1,"
            + "'senderId':1,'clientMsgId':1}",
        unique = true
    ),

    @CompoundIndex(
        name = "idx_message_history",
        def = "{'sessionId':1,'sequence':-1,'_id':-1}"
    ),

    @CompoundIndex(
        name = "uq_session_sequence",
        def = "{'sessionId':1,'sequence':1}",
        unique = true
    )

})
public class Message {

    @Id
    private String id;

    private UUID sessionId;

    private UUID senderId;

    private Role senderRole;

    private UUID clientMsgId;

    private long sequence;

    @Builder.Default
    private MessageType type = MessageType.TEXT;

    private CodeLanguage language;

    private String content;

    @CreatedDate
    private Instant createdAt;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public UUID getSessionId() {
		return sessionId;
	}

	public void setSessionId(UUID sessionId) {
		this.sessionId = sessionId;
	}

	public UUID getSenderId() {
		return senderId;
	}

	public void setSenderId(UUID senderId) {
		this.senderId = senderId;
	}

	public Role getSenderRole() {
		return senderRole;
	}

	public void setSenderRole(Role senderRole) {
		this.senderRole = senderRole;
	}

	public UUID getClientMsgId() {
		return clientMsgId;
	}

	public void setClientMsgId(UUID clientMsgId) {
		this.clientMsgId = clientMsgId;
	}

	public long getSequence() {
		return sequence;
	}

	public void setSequence(long sequence) {
		this.sequence = sequence;
	}

	public MessageType getType() {
		return type;
	}

	public void setType(MessageType type) {
		this.type = type;
	}

	public CodeLanguage getLanguage() {
		return language;
	}

	public void setLanguage(CodeLanguage language) {
		this.language = language;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Message(String id, UUID sessionId, UUID senderId, Role senderRole, UUID clientMsgId, long sequence,
			MessageType type, CodeLanguage language, String content, Instant createdAt) {
		super();
		this.id = id;
		this.sessionId = sessionId;
		this.senderId = senderId;
		this.senderRole = senderRole;
		this.clientMsgId = clientMsgId;
		this.sequence = sequence;
		this.type = type;
		this.language = language;
		this.content = content;
		this.createdAt = createdAt;
	}

	public Message() {
		super();
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() {
		return "Message [id=" + id + ", sessionId=" + sessionId + ", senderId=" + senderId + ", senderRole="
				+ senderRole + ", clientMsgId=" + clientMsgId + ", sequence=" + sequence + ", type=" + type
				+ ", language=" + language + ", content=" + content + ", createdAt=" + createdAt + "]";
	}
    
    
}
