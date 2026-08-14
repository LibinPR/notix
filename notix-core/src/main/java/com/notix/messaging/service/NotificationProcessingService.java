package com.notix.messaging.service;

import com.notix.config.AsyncConfig;
import com.notix.messaging.dto.NotificationMessage;
import com.notix.notification.repository.ProcessedEventRepository;

// import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationProcessingService {

    private final AsyncConfig asyncConfig;
    private final ProcessedEventRepository processedEventRepository;

    public NotificationProcessingService(
            ProcessedEventRepository processedEventRepository, AsyncConfig asyncConfig
    ) {
        this.processedEventRepository = processedEventRepository;
        this.asyncConfig = asyncConfig;
    }

    @Transactional
    public boolean process(NotificationMessage message) {

        String eventId = message.eventId().toString();

        int inserted = processedEventRepository.claimEvent(eventId);

          if(inserted == 0){
            System.out.println(
              "[NOTIFICATION] Duplicate Event | eventId="
                      + eventId
            );
            return false;
          }

          System.out.println(
            "[NOTIFICATION] Processing Event | eventId="
                      + eventId
          );

        //Business processing will eventually happen here

        System.out.println(
          "[NOTIFICATION] Processing Event | eventId="
                +eventId
        );

        //business processing...
        return true;
    }
}