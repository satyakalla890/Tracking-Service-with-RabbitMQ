package com.tracking.consumer.service;

import com.tracking.consumer.dto.UserActivityEvent;
import com.tracking.consumer.model.UserActivity;
import com.tracking.consumer.repository.UserActivityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class EventConsumerServiceTest {

    @Mock
    private UserActivityRepository repository;

    @InjectMocks
    private EventConsumerService consumerService;

    @Test
    public void consumeEvent_ShouldSaveToDatabase() {
        UserActivityEvent event = UserActivityEvent.builder()
                .user_id(1)
                .event_type("login")
                .timestamp(LocalDateTime.now())
                .metadata(new HashMap<>())
                .build();

        consumerService.consumeEvent(event);

        verify(repository, times(1)).save(any(UserActivity.class));
    }
}
