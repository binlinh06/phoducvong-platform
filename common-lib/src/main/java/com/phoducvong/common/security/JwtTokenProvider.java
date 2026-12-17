package com.phoducvong.common.security;

import com.phoducvong.common.exception.BusinessException;
import com.phoducvong.common.exception.ErrorCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class JwtTokenProvider {

    public static final String CLAIM_USERNAME = "username";
    public static final String CLAIM_ROLES = "roles";
    public static final String CLAIM_STORE_ID = "storeId";
    public static final String CLAIM_TOKEN_TYPE = "type";
    public static final String TYPE_ACCESS = "ACCESS";
    public static final String TYPE_REFRESH = "REFRESH";

    private final SecretKey secretKey;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtTokenProvider(String secret, long accessExpirationMs, long refreshExpirationMs) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 32 bytes for HS256");
        }
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String generateAccessToken(UUID userId, String username, List<String> roles, UUID storeId) {
        return generateToken(userId, username, roles, storeId, TYPE_ACCESS, accessExpirationMs);
    }

    public String generateRefreshToken(UUID userId, String username, List<String> roles, UUID storeId) {
        return generateToken(userId, username, roles, storeId, TYPE_REFRESH, refreshExpirationMs);
    }

    private String generateToken(UUID userId, String username, List<String> roles, UUID storeId,
                                 String tokenType, long expirationMs) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(expirationMs);

        var builder = Jwts.builder()
                .subject(userId.toString())
                .claim(CLAIM_USERNAME, username)
                .claim(CLAIM_ROLES, roles == null ? List.of() : roles)
                .claim(CLAIM_TOKEN_TYPE, tokenType)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(secretKey);

        if (storeId != null) {
            builder.claim(CLAIM_STORE_ID, storeId.toString());
        }

        return builder.compact();
    }

    public JwtClaims parseAndValidate(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            UUID userId = UUID.fromString(claims.getSubject());
            String username = claims.get(CLAIM_USERNAME, String.class);
            String storeIdRaw = claims.get(CLAIM_STORE_ID, String.class);
            UUID storeId = (storeIdRaw != null && !storeIdRaw.isBlank()) ? UUID.fromString(storeIdRaw) : null;
            String tokenType = claims.get(CLAIM_TOKEN_TYPE, String.class);

            Object rolesObj = claims.get(CLAIM_ROLES);
            List<String> roles = List.of();
            if (rolesObj instanceof List<?> list) {
                roles = list.stream().map(Object::toString).toList();
            }

            return new JwtClaims(
                    userId,
                    username,
                    roles,
                    storeId,
                    tokenType,
                    claims.getIssuedAt().toInstant(),
                    claims.getExpiration().toInstant()
            );
        } catch (ExpiredJwtException ex) {
            throw new BusinessException(ErrorCode.AUTH_TOKEN_EXPIRED);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.AUTH_TOKEN_INVALID);
        }
    }
}
