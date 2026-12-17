package com.phoducvong.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RefundRequestedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        String correlationId,
        UUID orderId,
        UUID storeId,
        BigDecimal refundAmount,
        String refundReason,
        UUID requestedBy
) implements DomainEvent {
}
