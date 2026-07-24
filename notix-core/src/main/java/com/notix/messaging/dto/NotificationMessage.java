package com.notix.messaging.dto;

public record NotificationMessage(
  String eventId,
  String eventType,
  String productName
) {}
