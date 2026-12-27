package com.aether.controlplane.identity.token;

import com.aether.controlplane.identity.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Component
@Slf4j
public class JwtTokenProvider {

    private final JwtProperties jwtProperties;
    private final SecretKey signingKey;
    private final JwtParser jwtParser;

    public JwtTokenProvider(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.signingKey = Keys.hmacShaKeyFor(jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
        this.jwtParser = Jwts.parser()
            .verifyWith(signingKey)
            .requireIssuer(jwtProperties.issuer())
            .clockSkewSeconds(30)
            .build();
    }

    public String generateAccessToken(UUID userId) {
        Instant now = Instant.now();
        return Jwts.builder()
            .issuer(jwtProperties.issuer())
            .subject(userId.toString())
            .id(UUID.randomUUID().toString())
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plus(jwtProperties.accessTtl())))
            .signWith(signingKey, Jwts.SIG.HS256)
            .compact();
    }

    public Optional<AccessTokenClaims> parseAccessToken(String token) {
        try {
            Claims claims = jwtParser.parseSignedClaims(token).getPayload();
            Date issuedAt = claims.getIssuedAt();
            if (issuedAt == null) {
                return Optional.empty();
            }
            return Optional.of(new AccessTokenClaims(UUID.fromString(claims.getSubject()), issuedAt.toInstant()));
        } catch (JwtException | IllegalArgumentException exception) {
            log.debug("Rejected access token: {}", exception.getMessage());
            return Optional.empty();
        }
    }
}
