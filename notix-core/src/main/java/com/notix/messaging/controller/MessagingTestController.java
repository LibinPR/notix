package com.notix.messaging.controller;

import org.springframework.web.bind.annotation.RestController;

import com.notix.messaging.dto.NotificationMessage;
import com.notix.messaging.producer.NotificationProducer;

import java.util.UUID;

import org.springframework.web.bind.annotation.PostMapping;

@RestController
public class MessagingTestController {

  private final NotificationProducer notificationProducer;

  public MessagingTestController(NotificationProducer notificationProducer){
    this.notificationProducer = notificationProducer;
  }

  @PostMapping("/messaging/test")
  public String PublishMessage() {
            
      NotificationMessage message = new NotificationMessage(
        UUID.randomUUID().toString(),
        "PRODUCT_RESERVED",
        "iPhone 18"
      );

      notificationProducer.publish(message);
      return "Message Published Successfully";
  }
  
  
}
