package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;
import jakarta.validation.constraints.*;

import lombok.*;

import java.util.UUID;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.CodeLanguage;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.MessageType;
public class MessageRequestDto {

    @NotNull
    private UUID sessionId;

    @NotNull
    private UUID clientMsgId;

    @NotNull
    private MessageType type;

    private CodeLanguage language;

    @NotBlank
    @Size(max = 20000)
    private String content;

	public UUID getSessionId() {
		return sessionId;
	}

	public void setSessionId(UUID sessionId) {
		this.sessionId = sessionId;
	}

	public UUID getClientMsgId() {
		return clientMsgId;
	}

	public void setClientMsgId(UUID clientMsgId) {
		this.clientMsgId = clientMsgId;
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

	public MessageRequestDto(@NotNull UUID sessionId, @NotNull UUID clientMsgId, @NotNull MessageType type,
			CodeLanguage language, @NotBlank @Size(max = 20000) String content) {
		super();
		this.sessionId = sessionId;
		this.clientMsgId = clientMsgId;
		this.type = type;
		this.language = language;
		this.content = content;
	}

	public MessageRequestDto() {
		super();
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() {
		return "MessageRequestDto [sessionId=" + sessionId + ", clientMsgId=" + clientMsgId + ", type=" + type
				+ ", language=" + language + ", content=" + content + "]";
	}
    
}