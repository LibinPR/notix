package com.notix.messaging.consumer;

import com.notix.messaging.constants.RabbitMQConstants;
import com.notix.messaging.dto.NotificationMessage;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    @RabbitListener(
            queues = RabbitMQConstants.NOTIFICATION_PROCESSING_QUEUE
    )
    public void consume(NotificationMessage message) {

        System.out.println("================================");
        System.out.println("Message Received");
        System.out.println(message);
        System.out.println("================================");

    }
}