package com.__on_1_mentor_meet_labmetrix_internships_backend.service;

import java.net.URI;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;

@Service
public class PasswordRecoveryService {
    private static final Logger log = LoggerFactory.getLogger(PasswordRecoveryService.class);
    private final PasswordRecoveryStore store;
    private final PasswordRecoveryRateLimiter limiter;
    private final GmailPasswordRecoverySender gmail;
    private final Executor executor;
    private final String frontend;

    public PasswordRecoveryService(PasswordRecoveryStore store,
            PasswordRecoveryRateLimiter limiter, GmailPasswordRecoverySender gmail,
            @Qualifier("passwordRecoveryExecutor") Executor executor,
            @Value("${app.password-reset.frontend-url:${FRONTEND_URL:http://localhost:3000}}") String frontend) {
        this.store = store;
        this.limiter = limiter;
        this.gmail = gmail;
        this.executor = executor;
        this.frontend = validateFrontend(frontend);
    }

    static String validateFrontend(String value) {
        URI uri = URI.create(value);
        boolean localhost = "localhost".equalsIgnoreCase(uri.getHost()) || "127.0.0.1".equals(uri.getHost());
        String path = uri.getRawPath();
        if (uri.getHost() == null || uri.getRawUserInfo() != null || uri.getRawQuery() != null
                || uri.getRawFragment() != null || (path != null && !path.isEmpty() && !path.equals("/"))
                || !("https".equalsIgnoreCase(uri.getScheme())
                     || ("http".equalsIgnoreCase(uri.getScheme()) && localhost))) {
            throw new IllegalArgumentException("FRONTEND_URL must be an HTTPS origin or a local HTTP origin.");
        }
        return uri.toString().replaceAll("/+$", "");
    }

    public void request(Role role, String email, String remoteAddress) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        // This check is independent of whether the account exists.
        if (!gmail.isConfigured()) {
            log.warn("Password recovery mail configuration missing; provider=gmail");
            throw unavailable();
        }
        limiter.checkIp(remoteAddress, false);
        if (!limiter.claimEmail(role, normalized)) return;
        try {
            // Account lookup and mail delivery happen after submission, avoiding
            // different public responses for existing and unknown accounts.
            executor.execute(() -> deliver(role, normalized));
        } catch (RejectedExecutionException e) {
            log.warn("Password recovery executor queue is full");
            throw unavailable();
        }
    }

    public void checkResetAttempt(String remoteAddress) {
        limiter.checkIp(remoteAddress, true);
    }

    private static ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Password recovery temporarily unavailable.");
    }

    private void deliver(Role role, String email) {
        try {
            store.issue(role, email).ifPresent(reset -> {
                // Use the dedicated reset page, not the forgot-password form.
                String link = frontend + "/template/" + role.name().toLowerCase(Locale.ROOT)
                        + "-reset-password.html#token=" + reset.rawToken();
                String text = "Use the link below to reset your MentorMeet password:\n\n"
                        + link + "\n\nThis link expires in " + reset.lifetimeSeconds()
                        + " seconds and can be used only once. A newer link replaces an older link.\n"
                        + "If you did not request this change, ignore this message.";
                gmail.send(reset.email(), "MentorMeet password reset", text);
                log.info("Password recovery email submitted; provider=gmail, role={}", role.name());
            });
        } catch (DataAccessException e) {
            Throwable cause = e.getMostSpecificCause();
            String state = cause instanceof java.sql.SQLException sql ? sql.getSQLState() : "unknown";
            log.warn("Password recovery database job failed; role={}, type={}, sqlState={}",
                    role.name(), e.getClass().getSimpleName(), state);
        } catch (RuntimeException e) {
            // Never log recipient addresses, secrets, reset links or exception messages.
            log.warn("Password recovery job failed; role={}, type={}", role.name(), e.getClass().getSimpleName());
        }
    }
}
