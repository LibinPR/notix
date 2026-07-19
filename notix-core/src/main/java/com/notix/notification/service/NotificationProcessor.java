package com.notix.notification.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.notix.notification.entity.NotificationOutbox;
import com.notix.notification.repository.NotificationOutboxRepository;
import java.time.LocalDateTime;
import java.util.Optional;

import java.util.List;

@Service
public class NotificationProcessor {

  private final NotificationOutboxRepository repository;

  public NotificationProcessor(NotificationOutboxRepository repository) {
    this.repository = repository;
  }

  @Scheduled(fixedDelay = 5000)
  public void processNotification() {

    List<NotificationOutbox> pendingNotifications =
            repository.findByStatusAndNextRetryAtBefore(
                    "PENDING",
                    LocalDateTime.now()
            );

    for (NotificationOutbox notification : pendingNotifications) {
        System.out.println(
                "Processing event: "
                        + notification.getEventId()
        );

        if(notification.getEventId() == null) {
                System.out.println(
                        "Skipping legacy notification without eventId"
                );
                continue;
        }

        boolean existingProcessed =
                repository.existsByEventIdAndStatus(
                        notification.getEventId(),
                        "SENT"
                );

        if (existingProcessed) {
            System.out.println(
                    "Duplicate event detected for: "
                            + notification.getEventId()
            );

            notification.setStatus("FAILED");
            repository.save(notification);
            continue;
        }

        notification.setStatus("PROCESSING");
        notification.setProcessingStartedAt(
                LocalDateTime.now()
        );
        repository.save(notification);

        try {
            if (Math.random() < 0.3) {
                throw new RuntimeException(
                        "SMTP server unavailable"
                );
            }
            Thread.sleep(5000);

            notification.setStatus("SENT");
            repository.save(notification);

            System.out.println(
                    "Notification sent for : "
                            + notification.getProductName()
            );

        } catch (Exception e) {
            notification.setRetryCount(
                    notification.getRetryCount() + 1
            );
            notification.setLastError(
                    e.getMessage()
            );

            System.out.println(
                    "Retry count: "
                            + notification.getRetryCount()
            );

            if (notification.getRetryCount() < 5) {

                notification.setStatus("PENDING");

                notification.setNextRetryAt(
                        LocalDateTime.now()
                                .plusSeconds(
                                        notification.getRetryCount() * 10
                                )
                );

                System.out.println(
                        "Next retry at: "
                                + notification.getNextRetryAt()
                );
            } else {
                notification.setStatus("FAILED");
            }
            repository.save(notification);
        }
    }
  }

  @Scheduled(fixedDelay = 30000)
  public void recoverStuckNotifications() {

        LocalDateTime timeout = LocalDateTime.now().minusMinutes(1);

        List<NotificationOutbox> stuckNotifications = 
        repository.findByStatusAndProcessingStartedAtBefore(
                "PROCESSING",
                timeout
        );

        for(NotificationOutbox notification : stuckNotifications) {
                System.out.println(
                        "Recovering stuck notification: "
                                +notification.getEventId()
                );
                notification.setProcessingStartedAt(null);
                notification.setStatus("PENDING");

                repository.save(notification);
        }
  }
}
