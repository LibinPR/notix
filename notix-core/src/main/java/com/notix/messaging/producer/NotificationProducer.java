package com.notix.messaging.producer;

import com.notix.messaging.constants.RabbitMQConstants;
import com.notix.messaging.dto.NotificationMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class NotificationProducer {

    private final RabbitTemplate rabbitTemplate;

    public NotificationProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(NotificationMessage message) {

        rabbitTemplate.convertAndSend(
                RabbitMQConstants.NOTIFICATION_EXCHANGE,
                // "notification.invalid.exchange",
                RabbitMQConstants.NOTIFICATION_CREATED,
                // "notification.invalid",
                message
        );

    }
}