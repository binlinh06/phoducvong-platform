package com.phoducvong.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.phoducvong.common.security.JwtTokenProvider;
import com.phoducvong.common.security.SecurityHeaders;
import com.phoducvong.gateway.config.GatewaySecurityProperties;
import com.phoducvong.gateway.filter.JwtAuthenticationGlobalFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class JwtAuthenticationGlobalFilterTest {

    private static final String SECRET = "PhoBoDucVongGatewayTestSecretKeyAtLeast32Bytes!!";

    private JwtTokenProvider jwtTokenProvider;
    private JwtAuthenticationGlobalFilter filter;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider(SECRET, 60_000L, 120_000L);
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        filter = new JwtAuthenticationGlobalFilter(jwtTokenProvider, new GatewaySecurityProperties(), objectMapper);
    }

    @Test
    void publicPingEndpointShouldPassWithoutJwt() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/v1/auth/ping"));
        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            captured.set(ex);
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();

        assertThat(captured.get()).isNotNull();
        assertThat(captured.get().getRequest().getHeaders().getFirst(SecurityHeaders.X_TRACE_ID)).isNotBlank();
    }

    @Test
    void protectedEndpointWithoutJwtShouldReturnUnauthorized() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.post("/api/v1/orders/checkout"));
        GatewayFilterChain chain = ex -> Mono.error(new AssertionError("Should not reach downstream"));

        filter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void protectedEndpointWithValidJwtShouldStripSpoofedAndForwardVerifiedHeaders() {
        UUID userId = UUID.randomUUID();
        UUID storeId = UUID.randomUUID();
        String token = jwtTokenProvider.generateAccessToken(userId, "staff01", List.of("STAFF"), storeId);

        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/orders/mine")
                .header(SecurityHeaders.AUTHORIZATION, SecurityHeaders.BEARER_PREFIX + token)
                .header(SecurityHeaders.X_USER_ROLES, "ADMIN") // spoof attempt
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        filter.filter(exchange, ex -> {
            captured.set(ex);
            return Mono.empty();
        }).block();

        assertThat(captured.get()).isNotNull();
        var headers = captured.get().getRequest().getHeaders();
        assertThat(headers.getFirst(SecurityHeaders.X_USER_ID)).isEqualTo(userId.toString());
        assertThat(headers.getFirst(SecurityHeaders.X_USERNAME)).isEqualTo("staff01");
        assertThat(headers.getFirst(SecurityHeaders.X_USER_ROLES)).isEqualTo("STAFF");
        assertThat(headers.getFirst(SecurityHeaders.X_STORE_ID)).isEqualTo(storeId.toString());
    }

    @Test
    void guestQrOrderPathWithTableAndSessionHeadersShouldPassWithoutJwt() {
        MockServerHttpRequest request = MockServerHttpRequest.post("/api/v1/orders/guest/checkout")
                .header(SecurityHeaders.X_GUEST_SESSION_ID, "guest-abc-123")
                .header(SecurityHeaders.X_GUEST_TABLE_ID, UUID.randomUUID().toString())
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        filter.filter(exchange, ex -> {
            captured.set(ex);
            return Mono.empty();
        }).block();

        assertThat(captured.get()).isNotNull();
    }
}
