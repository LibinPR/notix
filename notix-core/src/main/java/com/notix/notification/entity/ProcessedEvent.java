package com.notix.notification.entity;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "processed_events")
public class ProcessedEvent {

    @Id
    private String eventId;

    private Instant processedAt;

    protected ProcessedEvent(){

    }

    public ProcessedEvent(String eventId) {
      this.eventId = eventId;
      this.processedAt = Instant.now();
    }

    public String getEventId() {
      return eventId;
    }

    public Instant getProcessedAt() {
      return processedAt;
    }
  
}
