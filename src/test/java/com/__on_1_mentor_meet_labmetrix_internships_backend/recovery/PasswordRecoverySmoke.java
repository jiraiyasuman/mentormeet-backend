
package com.__on_1_mentor_meet_labmetrix_internships_backend.recovery;

import java.lang.reflect.Proxy;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.Executor;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;

import com.__on_1_mentor_meet_labmetrix_internships_backend.service.PasswordRecoveryService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.PasswordRecoveryStore;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.PasswordRecoveryRateLimiter;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.PasswordRecoveryTokens;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.GmailPasswordRecoverySender;

import com.__on_1_mentor_meet_labmetrix_internships_backend.controller.MentorPasswordResetController;
import com.__on_1_mentor_meet_labmetrix_internships_backend.controller.StudentPasswordResetController;

import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ResetPasswordRequestDto;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ForgotPasswordRequestDto;

public class PasswordRecoverySmoke {

    private static final String REGISTERED_EMAIL =
            "example@example.test";

    private static final String UNKNOWN_EMAIL =
            "missing@example.test";

    private static final String FRONTEND_URL =
            "https://example.test";

    private static final String REMOTE_ADDRESS =
            "127.0.0.1";

    private static final String NEW_PASSWORD =
            "NewPassword#2026";

    private static final long TOKEN_LIFETIME_SECONDS = 900L;

    /*
     * Assertion utilities
     */

    static void check(boolean condition, String description) {

        if (!condition) {
            throw new AssertionError(description);
        }
    }

    static void reject(Runnable action) {

        expectStatus(action, 400);
    }

    static void expectStatus(Runnable action, int expectedStatus) {

        try {

            action.run();

            throw new AssertionError(
                    "Request unexpectedly succeeded. Expected HTTP "
                            + expectedStatus
            );

        } catch (ResponseStatusException exception) {

            check(
                    exception.getStatusCode().value() == expectedStatus,
                    "Expected HTTP " + expectedStatus
                            + " but received "
                            + exception.getStatusCode().value()
            );
        }
    }

    /*
     * Mock PostgreSQL database.
     *
     * Validates SQL contracts and application branches.
     * Does not execute real PostgreSQL transactions.
     */

    static final class FakeDb extends JdbcTemplate {

        private final UUID owner = UUID.randomUUID();

        private String hash;

        private boolean expired;

        private boolean changed;

        private boolean revoked;

        private Role role = Role.MENTOR;

        String table() {

            return role == Role.MENTOR
                    ? "mentor_user"
                    : "student_user";
        }

        String resetTable() {

            return role == Role.MENTOR
                    ? "mentor_password_reset_token"
                    : "student_password_reset_token";
        }

        void resetState(Role selectedRole) {

            this.role = selectedRole;
            this.hash = null;
            this.expired = false;
            this.changed = false;
            this.revoked = false;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> List<T> query(
                String sql,
                RowMapper<T> mapper,
                Object... args) {

            try {

                /*
                 * Account lookup by registered email.
                 */

                if (sql.contains("where email=?")) {

                    if (!REGISTERED_EMAIL.equals(args[0])) {

                        return List.of();
                    }

                    check(
                            sql.contains("from " + table()),
                            "Incorrect role-specific account table"
                    );

                    ResultSet resultSet = (ResultSet)
                            Proxy.newProxyInstance(
                                    getClass().getClassLoader(),
                                    new Class<?>[]{ResultSet.class},
                                    (proxy, method, arguments) -> {

                                        if ("getObject".equals(
                                                method.getName())) {

                                            return owner;
                                        }

                                        if ("getString".equals(
                                                method.getName())) {

                                            return REGISTERED_EMAIL;
                                        }

                                        return null;
                                    }
                            );

                    return List.of(
                            mapper.mapRow(resultSet, 0)
                    );
                }

                /*
                 * Password reset token lookup.
                 */

                if (sql.contains("where token=?")) {

                    check(
                            sql.contains("from " + resetTable()),
                            "Incorrect password reset table"
                    );

                    if (hash != null && hash.equals(args[0])) {

                        return List.of((T) owner);
                    }

                    return List.of();
                }

                /*
                 * Account locking during password reset.
                 */

                if (sql.contains("where id=?")
                        && sql.contains("for update")) {

                    return List.of((T) owner);
                }

                throw new AssertionError(
                        "Unexpected SQL query: " + sql
                );

            } catch (SQLException exception) {

                throw new AssertionError(
                        "Mock database query failed",
                        exception
                );
            }
        }

        @Override
        public int update(String sql, Object... args) {

            /*
             * Insert or rotate password reset token.
             */

            if (sql.startsWith("insert into")) {

                check(
                        sql.contains(resetTable()),
                        "Incorrect reset token target table"
                );

                check(
                        sql.contains(
                                "on conflict (" + table() + ")"
                        ),
                        "Missing unique owner token rotation"
                );

                check(
                        args[0] instanceof String,
                        "Reset token hash must be a string"
                );

                check(
                        ((String) args[0]).matches("[0-9a-f]{64}"),
                        "Only SHA-256 token hashes should be stored"
                );

                check(
                        Long.valueOf(TOKEN_LIFETIME_SECONDS)
                                .equals(args[1]),
                        "Reset token must expire after 15 minutes"
                );

                hash = (String) args[0];

                expired = false;

                return 1;
            }

            /*
             * Consume password reset token.
             */

            if (sql.startsWith("delete from")) {

                if (expired
                        || hash == null
                        || !hash.equals(args[0])) {

                    return 0;
                }

                hash = null;

                return 1;
            }

            /*
             * Update account password.
             */

            if (sql.startsWith("update " + table())) {

                String expectedColumn =
                        role == Role.MENTOR
                                ? "set password=?"
                                : "set password_hash=?";

                check(
                        sql.contains(expectedColumn),
                        "Incorrect password column for role " + role
                );

                BCryptPasswordEncoder encoder =
                        new BCryptPasswordEncoder();

                check(
                        encoder.matches(
                                NEW_PASSWORD,
                                (String) args[0]
                        ),
                        "Password must be BCrypt encoded"
                );

                changed = true;

                return 1;
            }

            /*
             * Revoke existing refresh tokens.
             */

            if (sql.startsWith("update refresh_tokens")) {

                String expectedColumn =
                        role == Role.MENTOR
                                ? "mentor_id=?"
                                : "student_id=?";

                check(
                        sql.contains(expectedColumn),
                        "Refresh token revocation must be role-specific"
                );

                revoked = true;

                return 1;
            }

            throw new AssertionError(
                    "Unexpected SQL update: " + sql
            );
        }
    }

    /*
     * Mock Redis-based password recovery rate limiter.
     */

    static final class FakeLimiter
            extends PasswordRecoveryRateLimiter {

        private boolean allow = true;

        FakeLimiter() {

            super(null);
        }

        @Override
        public void checkIp(
                String remoteAddress,
                boolean consume) {

            // Redis access intentionally disabled for smoke testing.
        }

        @Override
        public boolean claimEmail(
                Role role,
                String email) {

            return allow;
        }

        void setAllow(boolean allow) {

            this.allow = allow;
        }
    }

    /*
     * Mock Gmail sender.
     *
     * Records messages without connecting to Gmail.
     */

    static final class FakeGmailSender
            extends GmailPasswordRecoverySender {

        private final List<String> recipients =
                new ArrayList<>();

        private final List<String> subjects =
                new ArrayList<>();

        private final List<String> messages =
                new ArrayList<>();

        FakeGmailSender() {

            super(
                    new ObjectMapper(),
                    "",
                    "",
                    "",
                    ""
            );
        }

        @Override
        public boolean isConfigured() {

            return true;
        }

        @Override
        public void send(
                String recipient,
                String subject,
                String text) {

            recipients.add(recipient);

            subjects.add(subject);

            messages.add(text);
        }

        List<String> getRecipients() {

            return recipients;
        }

        List<String> getSubjects() {

            return subjects;
        }

        List<String> getMessages() {

            return messages;
        }
    }

    /*
     * Test password reset token lifecycle.
     */

    private static void testTokenLifecycle(
            FakeDb db,
            PasswordRecoveryStore store) {

        for (Role role : List.of(
                Role.MENTOR,
                Role.STUDENT)) {

            db.resetState(role);

            check(
                    store.issue(role, UNKNOWN_EMAIL).isEmpty(),
                    "Unknown account must not receive a token"
            );

            var firstToken = store.issue(
                    role,
                    REGISTERED_EMAIL
            ).orElseThrow();

            check(
                    !firstToken.toString().contains(
                            firstToken.rawToken()
                    ),
                    "Raw token must be redacted"
            );

            check(
                    db.hash.equals(
                            PasswordRecoveryTokens.hashToken(
                                    firstToken.rawToken()
                            )
                    ),
                    "Database must store only the token hash"
            );

            /*
             * A newly issued token invalidates the previous token.
             */

            var secondToken = store.issue(
                    role,
                    REGISTERED_EMAIL
            ).orElseThrow();

            reject(() -> store.consume(
                    role,
                    firstToken.rawToken(),
                    NEW_PASSWORD
            ));

            /*
             * Expired tokens must be rejected.
             */

            db.expired = true;

            reject(() -> store.consume(
                    role,
                    secondToken.rawToken(),
                    NEW_PASSWORD
            ));

            /*
             * Invalid passwords must be rejected.
             */

            var thirdToken = store.issue(
                    role,
                    REGISTERED_EMAIL
            ).orElseThrow();

            reject(() -> store.consume(
                    role,
                    thirdToken.rawToken(),
                    "short"
            ));

            /*
             * Valid password reset.
             */

            store.consume(
                    role,
                    thirdToken.rawToken(),
                    NEW_PASSWORD
            );

            check(
                    db.changed,
                    "Account password was not updated"
            );

            check(
                    db.revoked,
                    "Refresh tokens were not revoked"
            );

            /*
             * A consumed token cannot be reused.
             */

            reject(() -> store.consume(
                    role,
                    thirdToken.rawToken(),
                    NEW_PASSWORD
            ));

            System.out.println(
                    "PASS: Token lifecycle for " + role
            );
        }
    }

    /*
     * Test password validation.
     */

    private static void testPasswordValidation() {

        reject(() ->
                PasswordRecoveryTokens.validatePassword(
                        "short"
                )
        );

        reject(() ->
                PasswordRecoveryTokens.validatePassword(
                        "😀".repeat(20)
                )
        );

        System.out.println(
                "PASS: Password validation"
        );
    }

    /*
     * Test asynchronous Gmail delivery.
     */

    private static void testAsynchronousDelivery(
            FakeDb db,
            FakeLimiter limiter,
            FakeGmailSender gmail,
            Queue<Runnable> jobs,
            PasswordRecoveryService recovery) {

        limiter.setAllow(true);

        db.resetState(Role.MENTOR);

        recovery.request(
                Role.MENTOR,
                UNKNOWN_EMAIL,
                REMOTE_ADDRESS
        );

        recovery.request(
                Role.MENTOR,
                "Example@Example.Test",
                REMOTE_ADDRESS
        );

        check(
                gmail.getMessages().isEmpty(),
                "Mail must not be sent synchronously"
        );

        check(
                jobs.size() == 2,
                "Both requests must be submitted asynchronously"
        );

        jobs.remove().run();

        jobs.remove().run();

        check(
                gmail.getMessages().size() == 1,
                "Only registered accounts should receive email"
        );

        check(
                gmail.getRecipients().get(0)
                        .equals(REGISTERED_EMAIL),
                "Email must be sent to the registered address"
        );

        check(
                gmail.getMessages().get(0).contains(
                        "/template/mentor-reset-password.html#token="
                ),
                "Incorrect mentor reset URL"
        );

        check(
                gmail.getSubjects().get(0)
                        .equals("MentorMeet password reset"),
                "Incorrect password recovery email subject"
        );

        /*
         * Student password recovery.
         */

        db.resetState(Role.STUDENT);

        recovery.request(
                Role.STUDENT,
                REGISTERED_EMAIL,
                REMOTE_ADDRESS
        );

        check(
                jobs.size() == 1,
                "Student recovery must be asynchronous"
        );

        jobs.remove().run();

        check(
                gmail.getMessages().size() == 2,
                "Student recovery email was not sent"
        );

        check(
                gmail.getMessages().get(1).contains(
                        "/template/student-reset-password.html#token="
                ),
                "Incorrect student reset URL"
        );

        System.out.println(
                "PASS: Asynchronous Gmail delivery"
        );
    }

    /*
     * Test password recovery email cooldown.
     */

    private static void testRateLimiter(
            FakeLimiter limiter,
            Queue<Runnable> jobs,
            PasswordRecoveryService recovery) {

        limiter.setAllow(false);

        recovery.request(
                Role.MENTOR,
                REGISTERED_EMAIL,
                REMOTE_ADDRESS
        );

        check(
                jobs.isEmpty(),
                "Cooldown must suppress duplicate requests"
        );

        limiter.setAllow(true);

        System.out.println(
                "PASS: Password recovery cooldown"
        );
    }

    /*
     * Test DTO sensitive data redaction.
     */

    private static void testDtoRedaction() {

        ResetPasswordRequestDto resetRequest =
                new ResetPasswordRequestDto(
                        "secret",
                        NEW_PASSWORD
                );

        check(
                !resetRequest.toString().contains("secret"),
                "Reset token must be redacted"
        );

        check(
                !resetRequest.toString().contains(NEW_PASSWORD),
                "New password must be redacted"
        );

        ForgotPasswordRequestDto forgotRequest =
                new ForgotPasswordRequestDto(
                        "secret@example.test"
                );

        check(
                !forgotRequest.toString().contains("secret"),
                "Forgot password email must be redacted"
        );

        System.out.println(
                "PASS: DTO sensitive data redaction"
        );
    }

    /*
     * Test missing Gmail configuration.
     */

    private static void testMissingGmailConfiguration(
            PasswordRecoveryStore store,
            FakeLimiter limiter,
            Executor executor) {

        GmailPasswordRecoverySender unconfigured =
                new GmailPasswordRecoverySender(
                        new ObjectMapper(),
                        "",
                        "",
                        "",
                        ""
                );

        PasswordRecoveryService recovery =
                new PasswordRecoveryService(
                        store,
                        limiter,
                        unconfigured,
                        executor,
                        FRONTEND_URL
                );

        expectStatus(
                () -> recovery.request(
                        Role.MENTOR,
                        UNKNOWN_EMAIL,
                        REMOTE_ADDRESS
                ),
                503
        );

        System.out.println(
                "PASS: Missing Gmail configuration returns HTTP 503"
        );
    }

    /*
     * Create mock servlet request.
     */

    private static HttpServletRequest createHttpRequest() {

        return (HttpServletRequest)
                Proxy.newProxyInstance(
                        PasswordRecoverySmoke.class.getClassLoader(),
                        new Class<?>[]{HttpServletRequest.class},
                        (proxy, method, arguments) -> {

                            if ("getRemoteAddr".equals(
                                    method.getName())) {

                                return REMOTE_ADDRESS;
                            }

                            return null;
                        }
                );
    }

    /*
     * Test mentor and student forgot-password controllers.
     */

    private static void testControllers(
            FakeLimiter limiter,
            PasswordRecoveryService recovery,
            Queue<Runnable> jobs) {

        HttpServletRequest request =
                createHttpRequest();

        MentorPasswordResetController mentorController =
                new MentorPasswordResetController(
                        (token, password) -> {},
                        recovery
                );

        StudentPasswordResetController studentController =
                new StudentPasswordResetController(
                        (token, password) -> {},
                        recovery
                );

        /*
         * Prevent database jobs while testing public responses.
         */

        limiter.setAllow(false);

        try {

            var mentorResponse = mentorController.forgot(
                    new ForgotPasswordRequestDto(
                            REGISTERED_EMAIL
                    ),
                    request
            );

            var studentResponse = studentController.forgot(
                    new ForgotPasswordRequestDto(
                            UNKNOWN_EMAIL
                    ),
                    request
            );

            check(
                    mentorResponse.getStatusCode().value() == 202,
                    "Mentor forgot-password must return HTTP 202"
            );

            check(
                    studentResponse.getStatusCode().value() == 202,
                    "Student forgot-password must return HTTP 202"
            );

            check(
                    java.util.Objects.equals(
                            mentorResponse.getBody(),
                            studentResponse.getBody()
                    ),
                    "Existing and unknown account responses must match"
            );

            check(
                    jobs.isEmpty(),
                    "Rate-limited controller requests must not queue jobs"
            );

        } finally {

            limiter.setAllow(true);
        }

        System.out.println(
                "PASS: Mentor and student controller responses"
        );
    }

    /*
     * Verify REST endpoint mappings.
     */

    private static void testEndpointMappings() {

        try {

            List<Class<?>> controllers = List.of(
                    MentorPasswordResetController.class,
                    StudentPasswordResetController.class
            );

            for (Class<?> controller : controllers) {

                PostMapping mapping = controller
                        .getDeclaredMethod(
                                "forgot",
                                ForgotPasswordRequestDto.class,
                                HttpServletRequest.class
                        )
                        .getAnnotation(PostMapping.class);

                check(
                        mapping != null,
                        "Forgot password endpoint requires @PostMapping"
                );

                boolean correctMapping =
                        Arrays.asList(mapping.value())
                                .contains("/forgot-password")
                        || Arrays.asList(mapping.path())
                                .contains("/forgot-password");

                check(
                        correctMapping,
                        "Incorrect forgot-password endpoint mapping"
                );
            }

        } catch (ReflectiveOperationException exception) {

            throw new AssertionError(
                    "Unable to verify controller mappings",
                    exception
            );
        }

        System.out.println(
                "PASS: REST endpoint mappings"
        );
    }

    /*
     * Smoke test entry point.
     */

    public static void main(String[] args) {

        System.out.println(
                "Starting MentorMeet password recovery smoke tests..."
        );

        FakeDb db = new FakeDb();

        BCryptPasswordEncoder passwordEncoder =
                new BCryptPasswordEncoder(4);

        PasswordRecoveryStore store =
                new PasswordRecoveryStore(
                        db,
                        passwordEncoder,
                        "15m"
                );

        FakeLimiter limiter =
                new FakeLimiter();

        FakeGmailSender gmail =
                new FakeGmailSender();

        Queue<Runnable> jobs =
                new ArrayDeque<>();

        Executor executor = jobs::add;

        /*
         * Matches the current five-argument constructor.
         *
         * No ObjectProvider<JavaMailSender> dependency.
         */

        PasswordRecoveryService recovery =
                new PasswordRecoveryService(
                        store,
                        limiter,
                        gmail,
                        executor,
                        FRONTEND_URL
                );

        testTokenLifecycle(db, store);

        testPasswordValidation();

        testAsynchronousDelivery(
                db,
                limiter,
                gmail,
                jobs,
                recovery
        );

        testRateLimiter(
                limiter,
                jobs,
                recovery
        );

        testDtoRedaction();

        testMissingGmailConfiguration(
                store,
                limiter,
                executor
        );

        testControllers(
                limiter,
                recovery,
                jobs
        );

        testEndpointMappings();

        System.out.println(
                "============================================"
        );

        System.out.println(
                "PASS: ALL PASSWORD RECOVERY SMOKE TESTS"
        );

        System.out.println(
                "============================================"
        );
    }
}
