package com.tracking.consumer.service;

import com.tracking.consumer.dto.UserActivityEvent;
import com.tracking.consumer.model.UserActivity;
import com.tracking.consumer.repository.UserActivityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventConsumerService {

    private final UserActivityRepository repository;

    @RabbitListener(queues = "${rabbitmq.queue.name:user_activity_events}")
    public void consumeEvent(UserActivityEvent event) {
        log.info("Received event from RabbitMQ: {}", event);
        try {
            UserActivity userActivity = UserActivity.builder()
                    .userId(event.getUser_id())
                    .eventType(event.getEvent_type())
                    .timestamp(event.getTimestamp())
                    .metadata(event.getMetadata())
                    .build();

            repository.save(userActivity);
            log.info("Event saved to database: {}", userActivity.getId());
        } catch (Exception e) {
            log.error("Error processing event: {}", e.getMessage(), e);
            // In a real scenarios, you might want to move this to a Dead Letter Queue
        }
    }
}
