package com.notix.notification.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification_outbox")
public class NotificationOutbox {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String productName;

  private String status;

  private String eventId;

  private Integer retryCount = 0;

  private String lastError;

  private LocalDateTime nextRetryAt;

  private LocalDateTime processingStartedAt;

  // Constructors, getters, and setters

  public NotificationOutbox() {
  }

  public NotificationOutbox(
          String eventId,
          String productName , 
          String status
        ) {
          this.eventId = eventId;
          this.productName = productName;
          this.status = status;
          this.retryCount = 0;
          this.nextRetryAt = LocalDateTime.now();
        }

  public Long getId() {
    return id;
  }

  public String getProductName() {
    return productName;
  }

  public void setProductName(String productName) {
    this.productName = productName;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public Integer getRetryCount() {
    return retryCount;
  }

  public void setRetryCount(Integer retryCount) {
    this.retryCount = retryCount;
  }

  public String getLastError() {
    return lastError;
  }

  public void setLastError(String lastError) {
    this.lastError = lastError;
  }

  public LocalDateTime getNextRetryAt() {
    return nextRetryAt;
  }

  public void setNextRetryAt(LocalDateTime nextRetryAt) {
    this.nextRetryAt = nextRetryAt;
  }

  public String getEventId() {
    return eventId;
  }

  public void setEventId(String eventId) {
    this.eventId = eventId;
  }

  public LocalDateTime getProcessingStartedAt() {
    return processingStartedAt;
  }

  public void setProcessingStartedAt(LocalDateTime processingStartedAt) {
    this.processingStartedAt = processingStartedAt;
  }
}