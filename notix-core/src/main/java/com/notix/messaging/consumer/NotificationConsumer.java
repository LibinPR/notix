package com.notix.messaging.consumer;

import com.notix.messaging.constants.RabbitMQConstants;
import com.notix.messaging.dto.NotificationMessage;
import com.rabbitmq.client.Channel;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    @RabbitListener(
            queues = RabbitMQConstants.NOTIFICATION_PROCESSING_QUEUE,
            ackMode = "MANUAL"
    )
    public void consume(
            NotificationMessage message,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag
    ) throws Exception {

        System.out.println("================================");
        System.out.println("Message Received");
        System.out.println(message);
        System.out.println("Delivery Tag: " + deliveryTag);
        System.out.println("================================");

        try {

            // Simulate business processing failure
            throw new RuntimeException("Simulated notification failure");

        } catch (Exception e) {

            System.out.println("Processing FAILED");
            System.out.println("Sending NACK with requeue=false");

            channel.basicNack(
                    deliveryTag,
                    false,
                    false
            );
        }
    }
}