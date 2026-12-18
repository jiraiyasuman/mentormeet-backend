package com.__on_1_mentor_meet_labmetrix_internships_backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GmailPasswordRecoverySender {
    private static final Logger log = LoggerFactory.getLogger(GmailPasswordRecoverySender.class);
    private final ObjectMapper json;
    private final HttpClient http;
    private final URI tokenUrl;
    private final URI sendUrl;
    private final String clientId;
    private final String clientSecret;
    private final String refreshToken;
    private final String from;
    private String accessToken;
    private Instant refreshAt = Instant.EPOCH;

    @Autowired
    public GmailPasswordRecoverySender(
            ObjectMapper json,
            @Value("${GMAIL_CLIENT_ID:}") String clientId,
            @Value("${GMAIL_CLIENT_SECRET:}") String clientSecret,
            @Value("${GMAIL_REFRESH_TOKEN:}") String refreshToken,
            @Value("${GMAIL_FROM_EMAIL:}") String from) {
        this(json, HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NEVER).build(),
                URI.create("https://oauth2.googleapis.com/token"),
                URI.create("https://gmail.googleapis.com/gmail/v1/users/me/messages/send"),
                clientId, clientSecret, refreshToken, from);
    }

    // Separate constructor enables a local HTTP test without real credentials.
    GmailPasswordRecoverySender(ObjectMapper json, HttpClient http, URI tokenUrl, URI sendUrl,
            String clientId, String clientSecret, String refreshToken, String from) {
        this.json = json;
        this.http = http;
        this.tokenUrl = tokenUrl;
        this.sendUrl = sendUrl;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.refreshToken = refreshToken;
        this.from = from;
    }

    public boolean isConfigured() {
        if (clientId.isBlank() || clientSecret.isBlank() || refreshToken.isBlank() || from.isBlank()) {
            return false;
        }
        try {
            mailbox(from);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static InternetAddress mailbox(String value) throws Exception {
        if (value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0) {
            throw new IllegalArgumentException("Invalid mailbox");
        }
        InternetAddress[] addresses = InternetAddress.parse(value, true);
        if (addresses.length != 1 || addresses[0].isGroup()) {
            throw new IllegalArgumentException("Expected one mailbox");
        }
        addresses[0].validate();
        return addresses[0];
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private synchronized String token() throws IOException, InterruptedException {
        if (accessToken != null && Instant.now().isBefore(refreshAt)) return accessToken;
        String body = "client_id=" + encode(clientId)
                + "&client_secret=" + encode(clientSecret)
                + "&refresh_token=" + encode(refreshToken)
                + "&grant_type=refresh_token";
        HttpRequest request = HttpRequest.newBuilder(tokenUrl)
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            String reason = "unknown";
            try {
                String candidate = json.readTree(response.body()).path("error").asText();
                if (java.util.Set.of("invalid_grant", "invalid_client", "invalid_request",
                        "unauthorized_client", "invalid_scope").contains(candidate)) reason = candidate;
            } catch (Exception ignored) { /* Never log a provider response body. */ }
            log.warn("Gmail OAuth refresh failed; HTTP={}, reason={}", response.statusCode(), reason);
            throw new IOException("Gmail OAuth refresh failed");
        }
        JsonNode payload = json.readTree(response.body());
        String next = payload.path("access_token").asText("");
        long seconds = payload.path("expires_in").asLong(0);
        if (next.isBlank() || seconds <= 0) throw new IOException("Invalid Gmail token response");
        accessToken = next;
        refreshAt = Instant.now().plusSeconds(Math.max(0, seconds - 60));
        return accessToken;
    }

    private synchronized void invalidate(String rejectedToken) {
        if (rejectedToken.equals(accessToken)) {
            accessToken = null;
            refreshAt = Instant.EPOCH;
        }
    }

    private HttpResponse<Void> sendRequest(String token, String body) throws IOException, InterruptedException {
        return http.send(HttpRequest.newBuilder(sendUrl)
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.discarding());
    }

    public void send(String recipient, String subject, String text) {
        try {
            MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
            message.setFrom(mailbox(from));
            message.setRecipient(Message.RecipientType.TO, mailbox(recipient));
            message.setSubject(subject, StandardCharsets.UTF_8.name());
            message.setText(text, StandardCharsets.UTF_8.name());
            message.saveChanges();
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            message.writeTo(bytes);
            String body = json.writeValueAsString(Map.of("raw",
                    Base64.getUrlEncoder().withoutPadding().encodeToString(bytes.toByteArray())));
            String token = token();
            HttpResponse<Void> response = sendRequest(token, body);
            // A rejected credential is safe to refresh and retry once. Do not
            // retry other failures: the provider may already have accepted mail.
            if (response.statusCode() == 401) {
                invalidate(token);
                response = sendRequest(token(), body);
            }
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("Gmail API send failed; HTTP={}", response.statusCode());
                throw new IOException("Gmail API send failed");
            }
        } catch (InterruptedException e) {
            log.warn("Gmail delivery interrupted");
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Gmail delivery interrupted");
        } catch (Exception e) {
            // No causes or response bodies: they can contain credentials or reset URLs.
            log.warn("Gmail delivery error; type={}", e.getClass().getSimpleName());
            throw new IllegalStateException("Gmail delivery failed (" + e.getClass().getSimpleName() + ")");
        }
    }
}
