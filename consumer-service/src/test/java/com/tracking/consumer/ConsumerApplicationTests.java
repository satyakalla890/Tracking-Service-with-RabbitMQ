package com.tracking.consumer;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import javax.sql.DataSource;

@SpringBootTest
@org.springframework.test.context.ActiveProfiles("test")
class ConsumerApplicationTests {

    @MockBean
    private RabbitTemplate rabbitTemplate;

    @MockBean
    private DataSource dataSource;

    @Test
    void contextLoads() {
    }

}
