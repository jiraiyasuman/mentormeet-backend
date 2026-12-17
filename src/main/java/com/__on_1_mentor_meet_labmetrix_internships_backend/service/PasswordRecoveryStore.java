package com.__on_1_mentor_meet_labmetrix_internships_backend.service;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.convert.DurationStyle;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;

/**
 * Transactional PostgreSQL storage for both existing reset-token tables.
 * The column token stores SHA-256, never the bearer token delivered by email.
 */
@Service
public class PasswordRecoveryStore {
    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;
    private final long expirySeconds;

    public PasswordRecoveryStore(JdbcTemplate jdbc, PasswordEncoder encoder,
            @Value("${app.password-reset.expiration:15m}") String expiry) {
        this.jdbc = jdbc;
        this.encoder = encoder;
        Duration duration = DurationStyle.detectAndParse(expiry);
        if (duration.compareTo(Duration.ofMinutes(1)) < 0 ||
                duration.compareTo(Duration.ofHours(1)) > 0) {
            throw new IllegalArgumentException("Password reset expiry must be between 1 and 60 minutes.");
        }
        this.expirySeconds = duration.getSeconds();
    }

    // All interpolated SQL identifiers are fixed constants, never user inputs.
    private record Tables(String users, String resets, String owner, String password, String refreshOwner) {
        static Tables forRole(Role role) {
            return switch (role) {
                case MENTOR -> new Tables("mentor_user", "mentor_password_reset_token",
                        "mentor_user", "password", "mentor_id");
                case STUDENT -> new Tables("student_user", "student_password_reset_token",
                        "student_user", "password_hash", "student_id");
                default -> throw new IllegalArgumentException("Unsupported recovery role");
            };
        }
    }

    private record Account(UUID id, String email) {}
    public record IssuedReset(String email, String rawToken, long lifetimeSeconds) {
        @Override public String toString() { return "IssuedReset[redacted]"; }
    }

    @Transactional
    public Optional<IssuedReset> issue(Role role, String normalizedEmail) {
        Tables t = Tables.forRole(role);
        // Both issue and consume lock the account first, serializing requests for one account.
        List<Account> accounts = jdbc.query(
                "select id,email from " + t.users + " where email=? and status='ACTIVE' for update",
                (rs, n) -> new Account(rs.getObject("id", UUID.class), rs.getString("email")),
                normalizedEmail);
        if (accounts.isEmpty()) return Optional.empty();

        Account account = accounts.get(0);
        String raw = PasswordRecoveryTokens.generate();
        String hash = PasswordRecoveryTokens.hashToken(raw);
        // Existing schema has one reset row per account. UPSERT rotates the old link safely.
        String sql = """
            insert into %s (token,expiry_date_time,%s,created_at,updated_at,created_by,updated_by,version)
            values (?, timezone('UTC',clock_timestamp()) + (? * interval '1 second'), ?,now(),now(),'PASSWORD_RESET','PASSWORD_RESET',0)
            on conflict (%s) do update
            set token=excluded.token, expiry_date_time=excluded.expiry_date_time,
                updated_at=now(), updated_by='PASSWORD_RESET', version=%s.version+1
            """.formatted(t.resets, t.owner, t.owner, t.resets);
        jdbc.update(sql, hash, expirySeconds, account.id);
        return Optional.of(new IssuedReset(account.email, raw, expirySeconds));
    }

    @Transactional
    public void consume(Role role, String rawToken, String newPassword) {
        PasswordRecoveryTokens.validatePassword(newPassword);
        String hash = PasswordRecoveryTokens.hashToken(rawToken);
        Tables t = Tables.forRole(role);

        List<UUID> owners = jdbc.query(
                "select " + t.owner + " from " + t.resets + " where token=?",
                (rs, n) -> rs.getObject(1, UUID.class), hash);
        if (owners.isEmpty()) throw PasswordRecoveryTokens.invalidToken();
        UUID user = owners.get(0);

        List<UUID> locked = jdbc.query(
                "select id from " + t.users + " where id=? and status='ACTIVE' for update",
                (rs, n) -> rs.getObject(1, UUID.class), user);
        if (locked.isEmpty()) throw PasswordRecoveryTokens.invalidToken();

        // Recheck after locking the user: a simultaneous issuance or consumption may
        // have replaced the token. Deleting it and changing the password are atomic.
        int claimed = jdbc.update("delete from " + t.resets +
                " where token=? and " + t.owner + "=? and expiry_date_time>timezone('UTC',clock_timestamp())",
                hash, user);
        if (claimed != 1) throw PasswordRecoveryTokens.invalidToken();

        String encoded = encoder.encode(newPassword);
        int changed = jdbc.update("update " + t.users + " set " + t.password
                + "=?,updated_at=now(),updated_by='PASSWORD_RESET',version=version+1 where id=?",
                encoded, user);
        if (changed != 1) throw new IllegalStateException("Password update failed");

        // Revoke existing refresh-token rows for this account. Already-issued access
        // JWTs remain valid until their normal expiry unless independently blacklisted.
        jdbc.update("update refresh_tokens set revoked_at=now(),updated_at=now(),"
                + "updated_by='PASSWORD_RESET',version=version+1 where "
                + t.refreshOwner + "=? and revoked_at is null", user);
    }
}
