package com.__on_1_mentor_meet_labmetrix_internships_backend.entity;

import java.time.Instant;
import java.util.Arrays;
import java.util.UUID;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.CodeLanguage;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.MessageType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="code_document")
public class CodeDocument extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
	    name = "session_id",
	    unique = true,
	    nullable = false
	)
	private MentorSession session;
	@Enumerated(EnumType.STRING)
	@Column(name = "language",nullable = false,updatable = false)
	private CodeLanguage language;
	@Column(
		    name = "snapshot",
		    nullable = false,
		    columnDefinition = "bytea"
		)
		private byte[] snapshot;
	@Column(name="revision",nullable = false)
	private long revision;
	@Column(name="last_stream_id")
	private String lastStreamId;
	public UUID getId() {
		return id;
	}
	public void setId(UUID id) {
		this.id = id;
	}
	
	public CodeLanguage getLanguage() {
		return language;
	}
	public void setLanguage(CodeLanguage language) {
		this.language = language;
	}
	public byte[] getSnapshot() {
		return snapshot;
	}
	public void setSnapshot(byte[] snapshot) {
		this.snapshot = snapshot;
	}
	public long getRevision() {
		return revision;
	}
	public void setRevision(long revision) {
		this.revision = revision;
	}
	public String getLastStreamId() {
		return lastStreamId;
	}
	public void setLastStreamId(String lastStreamId) {
		this.lastStreamId = lastStreamId;
	}
	
	public CodeDocument() {
		super();
		// TODO Auto-generated constructor stub
	}
	public CodeDocument(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		// TODO Auto-generated constructor stub
	}
	public MentorSession getSession() {
		return session;
	}
	public void setSession(MentorSession session) {
		this.session = session;
	}
	public CodeDocument(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version, UUID id,
			MentorSession session, CodeLanguage language, byte[] snapshot, long revision, String lastStreamId) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		this.id = id;
		this.session = session;
		this.language = language;
		this.snapshot = snapshot;
		this.revision = revision;
		this.lastStreamId = lastStreamId;
	}
	@Override
	public String toString() {
		return "CodeDocument [id=" + id + ", session=" + session + ", language=" + language + ", snapshot="
				+ Arrays.toString(snapshot) + ", revision=" + revision + ", lastStreamId=" + lastStreamId + "]";
	}
	
}
