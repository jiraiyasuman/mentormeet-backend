package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;
import java.util.UUID; import java.time.Instant; import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
public final class ServiceViews {
 private ServiceViews() {}
 public record Profile(UUID id,String username,String fullName,String specialization) {}
 public record Link(UUID id,UUID student,UUID mentor,MentorshipStatus status) {}
 public record Session(UUID id,UUID room,SessionStatus status,Instant start,int minutes) {}
 public record Code(UUID id,CodeLanguage language,byte[] snapshot,long revision) {}
 public record Run(UUID id,RunStatus status,String output,Integer exitCode) {}
 public record Chat(String id,UUID sessionId,UUID senderId,Role senderRole,UUID clientMsgId,long sequence,MessageType type,CodeLanguage language,String content,Instant createdAt) { @Override public String toString(){return "Chat[redacted]";} }
 public record Tokens(String accessToken, @com.fasterxml.jackson.annotation.JsonIgnore String refreshToken) {
  @Override
public String toString() {
	return "Tokens [accessToken=" + accessToken + ", refreshToken=" + refreshToken + "]";
}

  public String accessToken() {
	return accessToken;
}

  public String refreshToken() {
	return refreshToken;
}
 
 
 }
}