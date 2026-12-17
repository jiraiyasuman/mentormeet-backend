package com.__on_1_mentor_meet_labmetrix_internships_backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;

/**
 * Encodes the documented ZEGO Token04 AES-GCM wire format.
 * See https://www.zego.im/blog/3608.html (server Token04 example).
 * Generated only on the application server; the secret never enters the UI.
 */
@Component
public class ZegoTokenGenerator {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final ObjectMapper json;

    public ZegoTokenGenerator(ObjectMapper json) {
        this.json = json;
    }

    public String generate(long appId, String serverSecret, String room, String user,
                           Instant now, Instant expiry) {
        byte[] key = serverSecret.getBytes(StandardCharsets.UTF_8);
        if (appId <= 0 || appId > 0xffffffffL || key.length != 32
                || !room.matches("[A-Za-z0-9_]{1,64}") || !user.matches("[A-Za-z0-9_]{1,64}")
                || expiry.getEpochSecond() <= now.getEpochSecond()) {
            throw new IllegalArgumentException("Invalid ZEGO token parameters");
        }
        try {
            String permissions = json.writeValueAsString(Map.of(
                "room_id", room, "privilege", Map.of("1", 1, "2", 1),
                "stream_id_list", List.of()));
            byte[] claims = json.writeValueAsBytes(Map.of(
                "app_id", appId, "user_id", user, "nonce", RANDOM.nextInt(),
                "ctime", now.getEpochSecond(), "expire", expiry.getEpochSecond(),
                "payload", permissions));
            byte[] iv = new byte[12];
            RANDOM.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
            byte[] encrypted = cipher.doFinal(claims);
            // Expiry, IV length/IV, encrypted length/data (including tag), GCM flag.
            ByteBuffer frame = ByteBuffer.allocate(8 + 2 + iv.length + 2 + encrypted.length + 1);
            frame.putLong(expiry.getEpochSecond()).putShort((short) iv.length).put(iv);
            frame.putShort((short) encrypted.length).put(encrypted).put((byte) 1);
            return "04" + Base64.getEncoder().encodeToString(frame.array());
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to generate video token");
        }
    }
}
