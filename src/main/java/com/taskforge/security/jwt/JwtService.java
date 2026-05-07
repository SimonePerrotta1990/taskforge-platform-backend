package com.taskforge.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Locale;

@Service
public class JwtService {

    private final JwtProperties jwtProperties;
    private final SecretKey signingKey;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.signingKey = Keys.hmacShaKeyFor(jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Generates a signed JWT token for the given subject (usually an email).
     * The subject is normalized to prevent case-sensitivity issues.
     */
    public String generateToken(String subject) {
        String normalizedSubject = normalizeSubject(subject);

        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(jwtProperties.expirationMinutes() * 60);

        return Jwts.builder()
                .subject(normalizedSubject)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey)
                .compact();
    }

    /**
     * Extracts the subject from the token.
     */
    public String extractSubject(String token) {
        return parseAllClaims(token).getSubject();
    }

    /**
     * Validates token signature, expiration, and subject match against UserDetails.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        String tokenSubject = normalizeSubject(extractSubject(token));
        String expectedSubject = normalizeSubject(userDetails.getUsername());
        return tokenSubject.equals(expectedSubject) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        Date expiration = parseAllClaims(token).getExpiration();
        return expiration.before(new Date());
    }

    private Claims parseAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Normalizes subject strings to avoid authentication mismatches.
     */
    private String normalizeSubject(String subject) {
        return subject == null ? null : subject.trim().toLowerCase(Locale.ROOT);
    }
}