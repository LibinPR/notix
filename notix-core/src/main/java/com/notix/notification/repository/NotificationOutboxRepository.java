package com.notix.notification.repository;

import com.notix.notification.entity.NotificationOutbox;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface NotificationOutboxRepository extends JpaRepository<NotificationOutbox, Long> {
  List<NotificationOutbox> findByStatusAndNextRetryAtBefore(
    String status,
    LocalDateTime now
  );

  Optional<NotificationOutbox> findByEventIdAndStatus(
    String eventId,
    String status
  );

  boolean existsByEventIdAndStatus(
    String eventId,
    String status
  );

  List<NotificationOutbox> findByStatusAndProcessingStartedAtBefore(
    String status,
    LocalDateTime time
  );
}
