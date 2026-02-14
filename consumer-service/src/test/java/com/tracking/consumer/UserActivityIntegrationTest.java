package com.tracking.consumer;

import com.tracking.consumer.model.UserActivity;
import com.tracking.consumer.repository.UserActivityRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
public class UserActivityIntegrationTest {

    @Autowired
    private UserActivityRepository repository;

    @Test
    void testSaveAndRetrieveActivity() {
        UserActivity activity = UserActivity.builder()
                .userId(123)
                .eventType("login")
                .timestamp(LocalDateTime.now())
                .metadata(new HashMap<>())
                .build();

        repository.save(activity);

        List<UserActivity> activities = repository.findAll();
        assertThat(activities).hasSize(1);
        assertThat(activities.get(0).getUserId()).isEqualTo(123);
    }
}
