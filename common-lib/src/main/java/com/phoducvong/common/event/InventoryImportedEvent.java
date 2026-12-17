package com.phoducvong.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record InventoryImportedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        String correlationId,
        UUID transactionId,
        UUID storeId,
        UUID ingredientId,
        BigDecimal quantity,
        BigDecimal unitCost,
        BigDecimal totalCost
) implements DomainEvent {
}
