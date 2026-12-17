package com.phoducvong.common.event;

/**
 * Centralized RabbitMQ Exchange / Queue / Routing Key contracts
 * for Saga Pattern (Order <-> Voucher <-> Payment), KDS, and CQRS Analytics.
 */
public final class RabbitMqConstants {

    private RabbitMqConstants() {
    }

    // Exchanges
    public static final String ORDER_EXCHANGE = "phoducvong.order.exchange";
    public static final String PAYMENT_EXCHANGE = "phoducvong.payment.exchange";
    public static final String KITCHEN_EXCHANGE = "phoducvong.kitchen.exchange";
    public static final String INVENTORY_EXCHANGE = "phoducvong.inventory.exchange";
    public static final String DEAD_LETTER_EXCHANGE = "phoducvong.dlx";

    // Routing Keys
    public static final String RK_ORDER_CREATED = "order.created";
    public static final String RK_ORDER_COMPLETED = "order.completed";
    public static final String RK_ORDER_CANCELLED = "order.cancelled";
    public static final String RK_POS_ORDER_CREATED = "order.pos.created";

    public static final String RK_PAYMENT_SUCCEEDED = "payment.succeeded";
    public static final String RK_PAYMENT_FAILED = "payment.failed";
    public static final String RK_REFUND_REQUESTED = "payment.refund.requested";
    public static final String RK_PAYMENT_REFUNDED = "payment.refunded";

    public static final String RK_ORDER_ITEMS_READY = "kitchen.order.items.ready";
    public static final String RK_INVENTORY_IMPORTED = "inventory.imported";

    // Queues
    public static final String QUEUE_PAYMENT_ORDER_CREATED = "q.payment.order-created";
    public static final String QUEUE_ORDER_PAYMENT_RESULT = "q.order.payment-result";
    public static final String QUEUE_PAYMENT_REFUND = "q.payment.refund";
    public static final String QUEUE_KITCHEN_ORDERS = "q.kitchen.orders";
    public static final String QUEUE_ORDER_KITCHEN_READY = "q.order.kitchen-ready";
    public static final String QUEUE_ANALYTICS_EVENTS = "q.analytics.events";
}
