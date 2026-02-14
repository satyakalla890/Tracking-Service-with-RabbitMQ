package com.tracking.consumer;

import com.tracking.consumer.dto.UserActivityEvent;
import com.tracking.consumer.model.UserActivity;
import com.tracking.consumer.repository.UserActivityRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@ContextConfiguration(initializers = { UserActivityIntegrationTest.Initializer.class })
public class UserActivityIntegrationTest {

    @Container
    public static PostgreSQLContainer<?> postgreSQLContainer = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("user_activity_db")
            .withUsername("postgres")
            .withPassword("postgres_password");

    @Autowired
    private UserActivityRepository repository;

    static class Initializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        public void initialize(ConfigurableApplicationContext configurableApplicationContext) {
            TestPropertyValues.of(
                    "spring.datasource.url=" + postgreSQLContainer.getJdbcUrl(),
                    "spring.datasource.username=" + postgreSQLContainer.getUsername(),
                    "spring.datasource.password=" + postgreSQLContainer.getPassword(),
                    "spring.rabbitmq.host=localhost", // Mocked or skipped if not needed for pure DB test
                    "spring.jpa.hibernate.ddl-auto=create-drop")
                    .applyTo(configurableApplicationContext.getEnvironment());
        }
    }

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
