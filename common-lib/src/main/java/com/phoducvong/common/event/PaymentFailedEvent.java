package com.phoducvong.common.event;

import java.time.Instant;
import java.util.UUID;

public record PaymentFailedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        String correlationId,
        UUID paymentId,
        UUID orderId,
        UUID voucherId,
        String failureReason
) implements DomainEvent {
}
