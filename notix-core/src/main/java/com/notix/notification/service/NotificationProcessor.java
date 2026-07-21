package com.notix.notification.service;

import com.notix.notification.entity.NotificationOutbox;
import com.notix.redis.service.RedisLockService;
import com.notix.config.WorkerIdentity;
import com.notix.notification.repository.NotificationOutboxRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationProcessor {

    private static final String NOTIFICATION_LOCK =
            "lock:scheduler:notifications";

    private static final Duration LOCK_TTL =
            Duration.ofSeconds(30);

    private final NotificationOutboxRepository repository;
    private final RedisLockService redisLockService;
    private final WorkerIdentity workerIdentity;

    public NotificationProcessor(
            NotificationOutboxRepository repository,
            RedisLockService redisLockService,
            WorkerIdentity workerIdentity
    ) {
        this.repository = repository;
        this.redisLockService = redisLockService;
        this.workerIdentity = workerIdentity;
    }

    @Scheduled(fixedDelay = 5000)
    public void processNotification() {

        String workerId = workerIdentity.getWorkerId();

        boolean acquired = redisLockService.acquireLock(
                NOTIFICATION_LOCK,
                workerId,
                LOCK_TTL
        );

        if (!acquired) {
            System.out.println(
                    "Worker " + workerId +
                    " could not acquire notification lock. Skipping current run."
            );
            return;
        }

        System.out.println(
                "Worker " + workerId +
                " acquired notification lock."
        );

        try {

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

                if (notification.getEventId() == null) {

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

                    Thread.sleep(15000);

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

        } finally {

            boolean released = redisLockService.releaseLock(
                    NOTIFICATION_LOCK,
                    workerId
            );

            if (released) {
                System.out.println(
                        "Worker " + workerId +
                        " released notification lock."
                );
            } else {
                System.out.println(
                        "Worker " + workerId +
                        " could not release notification lock."
                );
            }
        }
    }

    @Scheduled(fixedDelay = 30000)
    public void recoverStuckNotifications() {

        LocalDateTime timeout =
                LocalDateTime.now().minusMinutes(1);

        List<NotificationOutbox> stuckNotifications =
                repository.findByStatusAndProcessingStartedAtBefore(
                        "PROCESSING",
                        timeout
                );

        for (NotificationOutbox notification : stuckNotifications) {

            System.out.println(
                    "Recovering stuck notification: "
                            + notification.getEventId()
            );

            notification.setProcessingStartedAt(null);
            notification.setStatus("PENDING");

            repository.save(notification);
        }
    }
}