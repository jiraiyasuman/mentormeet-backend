package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;
import java.time.Instant; import java.util.UUID; import jakarta.validation.constraints.*;
public final class DashboardDtos {
 public record Slot(@NotNull Instant startTime,@NotNull Instant endTime) {}
 public record AvailabilityView(UUID id, Instant startTime, Instant endTime) {}
 public record Booking(@NotNull UUID mentorId,@NotNull Instant startTime,@NotNull Instant endTime) {}
 public record Feedback(@NotNull UUID sessionId,@NotNull @Min(1) @Max(5) Integer rating,@NotBlank @Size(max=1000) String comments) {}
 public record Meeting(@NotNull UUID sessionId) {}
 public record SessionView(UUID id, UUID roomID, Instant startTime, Instant endTime,String status) {}
}