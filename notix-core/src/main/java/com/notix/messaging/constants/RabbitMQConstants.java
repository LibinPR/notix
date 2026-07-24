package com.notix.messaging.constants;

public final class RabbitMQConstants {

    private RabbitMQConstants() {
    }

    public static final String NOTIFICATION_EXCHANGE =
            "notification.exchange";

    public static final String NOTIFICATION_PROCESSING_QUEUE =
            "notification.processing.queue";

    public static final String NOTIFICATION_CREATED =
            "notification.created";
}