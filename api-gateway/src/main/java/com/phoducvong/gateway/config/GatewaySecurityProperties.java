package com.phoducvong.gateway.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.gateway")
public class GatewaySecurityProperties {

    private List<String> publicPaths = new ArrayList<>(List.of(
            "/actuator/**",
            "/api/v1/*/ping",
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/auth/refresh",
            "/api/v1/auth/guest-session",
            "/api/v1/payments/ipn/**"
    ));

    private List<String> publicGetPaths = new ArrayList<>(List.of(
            "/api/v1/catalog/**",
            "/api/v1/reviews/**"
    ));

    private List<String> guestQrPaths = new ArrayList<>(List.of(
            "/api/v1/carts/guest/**",
            "/api/v1/orders/guest/**",
            "/api/v1/payments/vietqr/**"
    ));
}
