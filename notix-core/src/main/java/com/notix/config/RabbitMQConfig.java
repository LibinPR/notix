package com.notix.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notix.messaging.constants.RabbitMQConstants;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;

import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // ============================================================
    // Message Converter
    // ============================================================

    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    // ============================================================
    // Main Exchange
    // ============================================================

    @Bean
    public TopicExchange notificationExchange() {

        return new TopicExchange(
                RabbitMQConstants.NOTIFICATION_EXCHANGE
        );
    }

    // ============================================================
    // Main Processing Queue
    // ============================================================

    @Bean
    public Queue notificationProcessingQueue() {

        return QueueBuilder
                .durable(
                        RabbitMQConstants.NOTIFICATION_PROCESSING_QUEUE
                )
                .withArgument(
                        "x-dead-letter-exchange",
                        RabbitMQConstants.NOTIFICATION_RETRY_EXCHANGE
                )
                .withArgument(
                        "x-dead-letter-routing-key",
                        RabbitMQConstants.NOTIFICATION_RETRY_ROUTING_KEY
                )
                .build();
    }

    // ============================================================
    // Main Queue Binding
    // ============================================================

    @Bean
    public Binding notificationBinding(
            Queue notificationProcessingQueue,
            TopicExchange notificationExchange
    ) {

        return BindingBuilder
                .bind(notificationProcessingQueue)
                .to(notificationExchange)
                .with(RabbitMQConstants.NOTIFICATION_CREATED);
    }

    // ============================================================
    // Retry Exchange
    // ============================================================

    @Bean
    public DirectExchange notificationRetryExchange() {

        return new DirectExchange(
                RabbitMQConstants.NOTIFICATION_RETRY_EXCHANGE
        );
    }

    // ============================================================
    // Retry Queue
    // ============================================================

    @Bean
    public Queue notificationRetryQueue() {

        return QueueBuilder
                .durable(
                        RabbitMQConstants.NOTIFICATION_RETRY_QUEUE
                )
                .withArgument(
                        "x-message-ttl",
                        5000
                )
                .withArgument(
                        "x-dead-letter-exchange",
                        RabbitMQConstants.NOTIFICATION_EXCHANGE
                )
                .withArgument(
                        "x-dead-letter-routing-key",
                        RabbitMQConstants.NOTIFICATION_CREATED
                )
                .build();
    }

    // ============================================================
    // Retry Queue Binding
    // ============================================================

    @Bean
    public Binding notificationRetryBinding(
            Queue notificationRetryQueue,
            DirectExchange notificationRetryExchange
    ) {

        return BindingBuilder
                .bind(notificationRetryQueue)
                .to(notificationRetryExchange)
                .with(
                        RabbitMQConstants.NOTIFICATION_RETRY_ROUTING_KEY
                );
    }

    // ============================================================
    // Dead Letter Exchange
    // ============================================================

    @Bean
    public DirectExchange notificationDeadLetterExchange() {

        return new DirectExchange(
                RabbitMQConstants.NOTIFICATION_DLX
        );
    }

    // ============================================================
    // Dead Letter Queue
    // ============================================================

    @Bean
    public Queue notificationDeadLetterQueue() {

        return new Queue(
                RabbitMQConstants.NOTIFICATION_DLQ,
                true
        );
    }

    // ============================================================
    // Dead Letter Queue Binding
    // ============================================================

    @Bean
    public Binding notificationDeadLetterBinding(
            Queue notificationDeadLetterQueue,
            DirectExchange notificationDeadLetterExchange
    ) {

        return BindingBuilder
                .bind(notificationDeadLetterQueue)
                .to(notificationDeadLetterExchange)
                .with(RabbitMQConstants.NOTIFICATION_FAILED);
    }

    // ============================================================
    // RabbitTemplate
    // ============================================================

    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter
    ) {

        RabbitTemplate rabbitTemplate =
                new RabbitTemplate(connectionFactory);

        rabbitTemplate.setMessageConverter(messageConverter);

        rabbitTemplate.setConfirmCallback(
                (correlationData, ack, cause) -> {

                    if (ack) {

                        System.out.println(
                                "Publisher Confirm ACK received"
                        );

                    } else {

                        System.out.println(
                                "Publisher Confirm FAILED: " + cause
                        );
                    }
                }
        );

        rabbitTemplate.setReturnsCallback(returned -> {

            System.out.println("============================");
            System.out.println("Publisher Return Received");
            System.out.println(
                    "Reply Code : " + returned.getReplyCode()
            );
            System.out.println(
                    "Reply Text : " + returned.getReplyText()
            );
            System.out.println(
                    "Exchange   : " + returned.getExchange()
            );
            System.out.println(
                    "Routing Key: " + returned.getRoutingKey()
            );
            System.out.println(
                    "Message    : " + returned.getMessage()
            );
            System.out.println("============================");
        });

        return rabbitTemplate;
    }
}