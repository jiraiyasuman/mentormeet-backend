package com.__on_1_mentor_meet_labmetrix_internships_backend.entity;

import lombok.*;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "message_sequences")
public class MessageSequence {

    @Id
    private String id;

    private long sequence;

	public MessageSequence(String id, long sequence) {
		super();
		this.id = id;
		this.sequence = sequence;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public long getSequence() {
		return sequence;
	}

	public void setSequence(long sequence) {
		this.sequence = sequence;
	}

	public MessageSequence() {
		super();
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() {
		return "MessageSequence [id=" + id + ", sequence=" + sequence + "]";
	}
    
}