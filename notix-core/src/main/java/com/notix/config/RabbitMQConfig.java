package com.notix.config;

import com.notix.messaging.constants.RabbitMQConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
// import org.springframework.amqp.rabbit.core.RabbitAdmin;
// import org.springframework.amqp.rabbit.core.RabbitTemplate;
// import org.springframework.amqp.core.Queue;
// import org.springframework.amqp.core.TopicExchange;
// import org.springframework.boot.CommandLineRunner;
// import org.springframework.context.ApplicationContext;
// import org.springframework.context.annotation.Bean;


@Configuration
public class RabbitMQConfig {

    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper){
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public TopicExchange notificationExchange() {
        return new TopicExchange(
                RabbitMQConstants.NOTIFICATION_EXCHANGE
        );
    }

    // @Bean
    // CommandLineRunner rabbitConnectionTest(RabbitTemplate rabbitTemplate) {
    //     return args -> {
    //         System.out.println("Sending test message...");
    //         rabbitTemplate.convertAndSend(
    //                 "notification.exchange",
    //                 "notification.created",
    //                 "Hello RabbitMQ"
    //         );
    //         System.out.println("Message sent.");
    //     };
    // }

    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter
    ) {

        RabbitTemplate rabbitTemplate = 
                new RabbitTemplate(connectionFactory);

        rabbitTemplate.setMessageConverter(messageConverter);

        return rabbitTemplate;
    }

    @Bean
    public Queue notificationProcessingQueue() {
        return new Queue(
                RabbitMQConstants.NOTIFICATION_PROCESSING_QUEUE,
                true
        );
    }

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
}