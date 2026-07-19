package com.notix.notification.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

  @Async("notificationExecutor")
  public void sendOrderConfirmation(String productName){
    
    System.out.println(
      Thread.currentThread().getName()
      + " -> Sending notification for : "
      +productName
    );

    try{
      Thread.sleep(10000);
    } catch (InterruptedException e) {
      throw new RuntimeException(e);
    }

    System.out.println(
      Thread.currentThread().getName()
      + " -> Notification sent for : "
      +productName
    );
  }
}