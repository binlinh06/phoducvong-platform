package com.phoducvong.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.phoducvong.common.exception.BusinessException;
import com.phoducvong.common.exception.ErrorCode;
import com.phoducvong.common.response.ApiResponse;
import com.phoducvong.common.security.JwtClaims;
import com.phoducvong.common.security.JwtTokenProvider;
import com.phoducvong.common.security.SecurityHeaders;
import com.phoducvong.gateway.config.GatewaySecurityProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationGlobalFilter implements GlobalFilter, Ordered {

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    private final JwtTokenProvider jwtTokenProvider;
    private final GatewaySecurityProperties securityProperties;
    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        String incomingTraceId = request.getHeaders().getFirst(SecurityHeaders.X_TRACE_ID);
        final String traceId = (incomingTraceId == null || incomingTraceId.isBlank())
                ? UUID.randomUUID().toString()
                : incomingTraceId;

        // Always strip client-supplied internal identity headers to prevent spoofing
        ServerHttpRequest.Builder sanitizedBuilder = request.mutate()
                .headers(headers -> {
                    headers.remove(SecurityHeaders.X_USER_ID);
                    headers.remove(SecurityHeaders.X_USERNAME);
                    headers.remove(SecurityHeaders.X_USER_ROLES);
                    headers.remove(SecurityHeaders.X_STORE_ID);
                    headers.set(SecurityHeaders.X_TRACE_ID, traceId);
                });

        if (HttpMethod.OPTIONS.equals(method)) {
            return chain.filter(exchange.mutate().request(sanitizedBuilder.build()).build());
        }

        String authHeader = request.getHeaders().getFirst(SecurityHeaders.AUTHORIZATION);
        boolean hasBearerToken = authHeader != null && authHeader.startsWith(SecurityHeaders.BEARER_PREFIX);

        boolean isPublic = matchesAny(path, securityProperties.getPublicPaths())
                || (HttpMethod.GET.equals(method) && matchesAny(path, securityProperties.getPublicGetPaths()));

        if (isPublic) {
            if (hasBearerToken) {
                try {
                    JwtClaims claims = jwtTokenProvider.parseAndValidate(authHeader.substring(SecurityHeaders.BEARER_PREFIX.length()));
                    applyIdentityHeaders(sanitizedBuilder, claims);
                } catch (BusinessException ignored) {
                    // Public endpoint remains accessible anonymously even if an old token is attached
                }
            }
            return chain.filter(exchange.mutate().request(sanitizedBuilder.build()).build());
        }

        // Guest QR flow (DINE_IN_QR without login, SRS v1.3)
        if (!hasBearerToken && matchesAny(path, securityProperties.getGuestQrPaths())) {
            String guestSessionId = request.getHeaders().getFirst(SecurityHeaders.X_GUEST_SESSION_ID);
            String guestTableId = request.getHeaders().getFirst(SecurityHeaders.X_GUEST_TABLE_ID);
            if (guestSessionId != null && !guestSessionId.isBlank()
                    && guestTableId != null && !guestTableId.isBlank()) {
                return chain.filter(exchange.mutate().request(sanitizedBuilder.build()).build());
            }
        }

        if (!hasBearerToken) {
            return writeErrorResponse(exchange, ErrorCode.UNAUTHORIZED, traceId);
        }

        try {
            String token = authHeader.substring(SecurityHeaders.BEARER_PREFIX.length()).trim();
            JwtClaims claims = jwtTokenProvider.parseAndValidate(token);
            if (!JwtTokenProvider.TYPE_ACCESS.equals(claims.tokenType())) {
                return writeErrorResponse(exchange, ErrorCode.AUTH_TOKEN_INVALID, traceId);
            }
            applyIdentityHeaders(sanitizedBuilder, claims);
            return chain.filter(exchange.mutate().request(sanitizedBuilder.build()).build());
        } catch (BusinessException ex) {
            return writeErrorResponse(exchange, ex.getErrorCode(), traceId);
        }
    }

    private void applyIdentityHeaders(ServerHttpRequest.Builder builder, JwtClaims claims) {
        builder.header(SecurityHeaders.X_USER_ID, claims.userId().toString());
        if (claims.username() != null) {
            builder.header(SecurityHeaders.X_USERNAME, claims.username());
        }
        if (claims.roles() != null && !claims.roles().isEmpty()) {
            builder.header(SecurityHeaders.X_USER_ROLES, String.join(",", claims.roles()));
        }
        if (claims.storeId() != null) {
            builder.header(SecurityHeaders.X_STORE_ID, claims.storeId().toString());
        }
    }

    private boolean matchesAny(String path, List<String> patterns) {
        if (patterns == null) {
            return false;
        }
        return patterns.stream().anyMatch(pattern -> PATH_MATCHER.match(pattern, path));
    }

    private Mono<Void> writeErrorResponse(ServerWebExchange exchange, ErrorCode errorCode, String traceId) {
        var response = exchange.getResponse();
        response.setStatusCode(HttpStatus.valueOf(errorCode.getHttpStatus()));
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        response.getHeaders().set(SecurityHeaders.X_TRACE_ID, traceId);

        ApiResponse<Void> body = ApiResponse.error(errorCode.getCode(), errorCode.getDefaultMessage(), traceId);
        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize error response", e);
            bytes = "{\"success\":false,\"code\":\"COMMON-401\"}".getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
