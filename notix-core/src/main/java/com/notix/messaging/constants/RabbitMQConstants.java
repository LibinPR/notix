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


    //Dead Letter infra
    public static final String NOTIFICATION_DLX =
                "notification.dlx";  //Dead Letter eXchange

    public static final String NOTIFICATION_DLQ =
                "notification.dlq";  //Deal Letter Queue

    public static final String NOTIFICATION_FAILED = 
                "notification.failed";

    public static final String NOTIFICATION_RETRY_EXCHANGE =
                "notification.retry.exchange";

    public static final String NOTIFICATION_RETRY_QUEUE = 
                "notification.retry.queue";

    public static final String NOTIFICATION_RETRY_ROUTING_KEY = 
                "notification.retry";

    public static final int MAX_RETRIES = 3;
}