package com.phoducvong.common.event;

import java.time.Instant;
import java.util.UUID;

public record OrderItemsReadyEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        String correlationId,
        UUID orderId,
        UUID storeId,
        UUID tableId
) implements DomainEvent {
}
