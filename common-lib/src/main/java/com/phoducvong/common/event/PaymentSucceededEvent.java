package com.phoducvong.common.event;

import com.phoducvong.common.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentSucceededEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        String correlationId,
        UUID paymentId,
        UUID orderId,
        UUID storeId,
        PaymentMethod paymentMethod,
        BigDecimal amount,
        Instant paidAt
) implements DomainEvent {
}
