package com.phoducvong.common.event;

import com.phoducvong.common.enums.OrderType;
import com.phoducvong.common.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        String correlationId,
        UUID orderId,
        UUID storeId,
        UUID customerId,
        UUID tableId,
        UUID voucherId,
        OrderType orderType,
        PaymentMethod paymentMethod,
        BigDecimal totalAmount,
        BigDecimal discountAmount,
        BigDecimal finalAmount
) implements DomainEvent {
}
