package com.__on_1_mentor_meet_labmetrix_internships_backend.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SessionExpiryJob {
    private final JdbcTemplate db;

    public SessionExpiryJob(JdbcTemplate db) { this.db = db; }

    @Scheduled(fixedDelayString = "${app.sessions.cleanup-delay-ms:30000}")
    public void finishExpiredSessions() {
        // One atomic PostgreSQL update; version increment preserves optimistic-lock semantics.
        // SCHEDULED without a join and expired ringing calls become MISSED, not feedback-eligible.
        db.update("""
                UPDATE sessions
                SET status=CASE WHEN status='ACTIVE' THEN 'ENDED' ELSE 'MISSED' END,
                    ended_at=CASE WHEN status='RINGING' AND ringing_deadline IS NOT NULL
                        THEN LEAST(ringing_deadline, scheduled_start+duration_min*interval '1 minute')
                        ELSE scheduled_start+duration_min*interval '1 minute' END,
                    updated_at=now(), updated_by='session-expiry', version=coalesce(version,0)+1
                WHERE status IN ('SCHEDULED','RINGING','ACTIVE')
                  AND (scheduled_start+duration_min*interval '1 minute'<=now()
                       OR (status='RINGING' AND ringing_deadline<=now()))
                """);
    }
}
