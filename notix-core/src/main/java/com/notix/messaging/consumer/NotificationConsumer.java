package com.notix.messaging.consumer;

import com.notix.messaging.constants.RabbitMQConstants;
import com.notix.messaging.dto.NotificationMessage;
import com.notix.messaging.service.NotificationProcessingService;
import com.rabbitmq.client.Channel;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Headers;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    private final RabbitTemplate rabbitTemplate;
    private final NotificationProcessingService processingService;

    private static final boolean SIMULATE_CRASH_BEFORE_ACK = true;

    public NotificationConsumer(
        RabbitTemplate rabbitTemplate,
        NotificationProcessingService processingService){
        this.rabbitTemplate = rabbitTemplate;
        this.processingService = processingService;
    }

    @RabbitListener(
            queues = RabbitMQConstants.NOTIFICATION_PROCESSING_QUEUE,
            ackMode = "MANUAL"
    )
    public void consume(
            NotificationMessage message,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag,
            @Headers Map<String , Object> headers
    ) throws Exception {

        Object retryCountHeader = headers.get("amqp_retryCount");

        int retryCount = retryCountHeader == null
                ? 0
                : Integer.parseInt(retryCountHeader.toString());

        System.out.println(
                "[NOTIFICATION] Received | eventId="
                        + message.eventId()
                        + " | retry="
                        + retryCount
        );
        try {
            boolean processed = processingService.process(message);
            
                if(!processed){
                    System.out.println(
                "[NOTIFICATION] Duplicate acknowledged | eventId="
                        + message.eventId()
        );

                channel.basicAck(
                        deliveryTag,
                        false
                );

                return;
            }

            System.out.println(
                    "[NOTIFICATION] Processing SUCCESS | eventId="
                            + message.eventId()
            );

            if (SIMULATE_CRASH_BEFORE_ACK) {

                System.out.println(
                        "[TEST] CRASHING BEFORE RABBITMQ ACK | eventId="
                                + message.eventId()
                );

                throw new RuntimeException(
                        "Simulated crash before RabbitMQ ACK"
                );
            }

            channel.basicAck(
                    deliveryTag,
                    false
            );

        } catch (Exception e) {
            if (retryCount < RabbitMQConstants.MAX_RETRIES) {

                System.out.println(
                        "[NOTIFICATION] RETRY | eventId="
                                + message.eventId()
                                + " | retry="
                                + retryCount
                );

                channel.basicNack(
                        deliveryTag,
                        false,
                        false
                );

            } else {

                System.out.println(
                        "[NOTIFICATION] DLQ | eventId="
                                + message.eventId()
                                + " | retry="
                                + retryCount
                );

                CorrelationData correlationData =
                        new CorrelationData(message.eventId().toString());

                rabbitTemplate.convertAndSend(
                        RabbitMQConstants.NOTIFICATION_DLX,
                        RabbitMQConstants.NOTIFICATION_FAILED,
                        message,
                        correlationData
                );

                CorrelationData.Confirm confirm =
                        correlationData.getFuture().get();

                if (confirm.isAck()) {

                    System.out.println(
                            "[NOTIFICATION] DLQ CONFIRMED | eventId="
                                    + message.eventId()
                    );

                    channel.basicAck(
                            deliveryTag,
                            false
                    );

                } else {

                    System.out.println(
                            "[NOTIFICATION] DLQ PUBLISH FAILED | eventId="
                                    + message.eventId()
                                    + " | reason="
                                    + confirm.getReason()
                    );

                    channel.basicNack(
                            deliveryTag,
                            false,
                            true
                    );
                }
            }
        }
    }
}