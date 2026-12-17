package com.phoducvong.common;

import com.phoducvong.common.enums.OrderStatus;
import com.phoducvong.common.exception.BusinessException;
import com.phoducvong.common.exception.ErrorCode;
import com.phoducvong.common.response.ApiResponse;
import com.phoducvong.common.security.JwtClaims;
import com.phoducvong.common.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommonLibTest {

    private static final String TEST_SECRET = "PhoBoDucVongTestSecretKeyMinimum32BytesLong!!";

    @Test
    void jwtTokenProviderShouldGenerateAndParseValidAccessToken() {
        JwtTokenProvider provider = new JwtTokenProvider(TEST_SECRET, 60_000L, 120_000L);
        UUID userId = UUID.randomUUID();
        UUID storeId = UUID.randomUUID();

        String token = provider.generateAccessToken(userId, "linh.admin", List.of("ADMIN", "MANAGER"), storeId);
        JwtClaims claims = provider.parseAndValidate(token);

        assertThat(claims.userId()).isEqualTo(userId);
        assertThat(claims.username()).isEqualTo("linh.admin");
        assertThat(claims.roles()).containsExactly("ADMIN", "MANAGER");
        assertThat(claims.storeId()).isEqualTo(storeId);
        assertThat(claims.tokenType()).isEqualTo(JwtTokenProvider.TYPE_ACCESS);
    }

    @Test
    void jwtTokenProviderShouldRejectInvalidToken() {
        JwtTokenProvider provider = new JwtTokenProvider(TEST_SECRET, 60_000L, 120_000L);

        assertThatThrownBy(() -> provider.parseAndValidate("invalid.jwt.token"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.AUTH_TOKEN_INVALID);
    }

    @Test
    void orderStatusCustomerCancellableShouldMatchSrsV13() {
        assertThat(OrderStatus.CHO_THANH_TOAN.isCustomerCancellable()).isTrue();
        assertThat(OrderStatus.CHO_XAC_NHAN.isCustomerCancellable()).isTrue();
        assertThat(OrderStatus.DA_XAC_NHAN.isCustomerCancellable()).isFalse();
        assertThat(OrderStatus.DANG_CHE_BIEN.isCustomerCancellable()).isFalse();
        assertThat(OrderStatus.SAN_SANG_LAY.isCustomerCancellable()).isFalse();
        assertThat(OrderStatus.HOAN_THANH.isTerminal()).isTrue();
    }

    @Test
    void apiResponseOkShouldWrapDataWithSuccessFlag() {
        ApiResponse<String> response = ApiResponse.ok("pong");
        assertThat(response.success()).isTrue();
        assertThat(response.code()).isEqualTo(ErrorCode.SUCCESS.getCode());
        assertThat(response.data()).isEqualTo("pong");
        assertThat(response.timestamp()).isNotNull();
    }
}
