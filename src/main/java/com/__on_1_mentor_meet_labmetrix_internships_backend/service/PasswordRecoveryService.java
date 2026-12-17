package com.__on_1_mentor_meet_labmetrix_internships_backend.service;

import java.net.URI;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;

@Service
public class PasswordRecoveryService {
    private static final Logger log = LoggerFactory.getLogger(PasswordRecoveryService.class);
    private final PasswordRecoveryStore store;
    private final PasswordRecoveryRateLimiter limiter;
    private final ObjectProvider<JavaMailSender> mailProvider;
    private final Executor executor;
    private final String frontend;
    private final String from;
    private final boolean mailCredentialsPresent;

    public PasswordRecoveryService(PasswordRecoveryStore store, PasswordRecoveryRateLimiter limiter,
            ObjectProvider<JavaMailSender> mailProvider,
            @Qualifier("passwordRecoveryExecutor") Executor executor,
            @Value("${app.password-reset.frontend-url:${FRONTEND_URL:http://localhost:3000}}") String frontend,
            @Value("${app.password-reset.mail-from:${spring.mail.username:}}") String from,
            @Value("${spring.mail.username:}") String smtpUser,
            @Value("${spring.mail.password:}") String smtpPassword) {
        this.store = store;
        this.limiter = limiter;
        this.mailProvider = mailProvider;
        this.executor = executor;
        this.frontend = validateFrontend(frontend);
        this.from = from;
        this.mailCredentialsPresent = !smtpUser.isBlank() && !smtpPassword.isBlank();
    }

    static String validateFrontend(String value) {
        URI uri = URI.create(value);
        boolean localhost = "localhost".equalsIgnoreCase(uri.getHost()) || "127.0.0.1".equals(uri.getHost());
        if (uri.getHost() == null || uri.getRawUserInfo() != null || uri.getRawQuery() != null
                || uri.getRawFragment() != null ||
                !("https".equalsIgnoreCase(uri.getScheme()) || ("http".equalsIgnoreCase(uri.getScheme()) && localhost))) {
            throw new IllegalArgumentException("Reset frontend URL must be HTTPS or a local HTTP origin.");
        }
        return uri.toString().replaceAll("/+$", "");
    }

    public void request(Role role, String email, String remoteAddress) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        JavaMailSender sender = mailProvider.getIfAvailable();
        // Return the same error for all addresses if subsystem configuration is absent.
        if (sender == null || from.isBlank() || !mailCredentialsPresent) {
            log.warn("Password recovery SMTP configuration missing. Check SMTP_USERNAME, SMTP_PASSWORD and sender.");
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Password recovery temporarily unavailable.");
        }
        limiter.checkIp(remoteAddress, false);
        if (!limiter.claimEmail(role, normalized)) return;
        try {
            // The response does not depend on the existence of the account or SMTP delivery time.
            executor.execute(() -> deliver(role, normalized, sender));
        } catch (RejectedExecutionException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Password recovery temporarily unavailable.");
        }
    }

    public void checkResetAttempt(String remoteAddress) {
        limiter.checkIp(remoteAddress, true);
    }

    private void deliver(Role role, String normalizedEmail, JavaMailSender sender) {
        try {
            store.issue(role, normalizedEmail).ifPresent(reset -> {
                // Fragment keeps the token out of HTTP access logs. The updated reset
                // page transfers it into a hidden input and removes it from the URL.
                String link = frontend + "/template/" + role.name().toLowerCase(Locale.ROOT)
                        + "-reset-password.html#token=" + reset.rawToken();
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(from);
                message.setTo(reset.email());
                message.setSubject("MentorMeet password reset");
                message.setText("Use the link below to reset your MentorMeet password:\n\n"
                        + link + "\n\nThis link expires in " + reset.lifetimeSeconds()
                        + " seconds and can be used only once. A newer link replaces an older link.\n"
                        + "If you did not request this change, ignore this message.");
                sender.send(message);
                log.info("Password recovery email submitted to SMTP; role={}", role.name());
            });
        } catch (RuntimeException e) {
            // Never log email, URL, token, SMTP secret, or the exception message.
            log.warn("Password recovery job failed; role={}, type={}", role.name(), e.getClass().getSimpleName());
        }
    }
}
