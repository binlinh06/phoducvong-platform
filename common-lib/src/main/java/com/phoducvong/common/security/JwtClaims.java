package com.phoducvong.common.security;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record JwtClaims(
        UUID userId,
        String username,
        List<String> roles,
        UUID storeId,
        String tokenType,
        Instant issuedAt,
        Instant expiresAt
) {
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }
}
