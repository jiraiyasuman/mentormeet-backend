package com.__on_1_mentor_meet_labmetrix_internships_backend.config.security;




import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.MentorUser;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.StudentUser;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;

    private final String issuer;
    private final String audience;

    private final long expiration;

    @Autowired
    public JwtService(JwtEncoder jwtEncoder, @Value("${app.jwt.issuer}") String issuer, @Value("${app.jwt.expiration}") long expiration, @Value("${app.jwt.audience}") String audience) {
		super();
		this.jwtEncoder = jwtEncoder;
		this.issuer = issuer;
		if (expiration <= 0 || issuer.isBlank() || audience.isBlank()) throw new IllegalArgumentException("Invalid JWT settings");
        this.expiration = expiration;
        this.audience = audience;
	}

	// Common JWT generation logic
    private String generateToken(
            UUID userId,
            String username,
            Role role) {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()

                .issuer(issuer)

                .subject(role.name() + ":" + userId)

                .audience(List.of(audience))

                .issuedAt(now)

                .expiresAt(now.plusSeconds(expiration))

                .id(UUID.randomUUID().toString())

                .claim("userId", userId.toString())

                .claim("username", username)

                .claim("role", role.name())

                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    // Generate JWT for Mentor
    public String generateMentorToken(MentorUser mentor) {

        return generateToken(
                mentor.getId(),
                mentor.getUsername(),
                Role.MENTOR
        );
    }

    // Generate JWT for Student
    public String generateStudentToken(StudentUser student) {

        return generateToken(
                student.getId(),
                student.getUsername(),
                Role.STUDENT
        );
    }
}