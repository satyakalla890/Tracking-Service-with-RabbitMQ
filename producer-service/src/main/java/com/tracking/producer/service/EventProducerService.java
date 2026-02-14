package com.tracking.producer.service;

import com.tracking.producer.dto.UserActivityEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventProducerService {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.name:user_activity_exchange}")
    private String exchange;

    @Value("${rabbitmq.routing.key:user_activity_routing_key}")
    private String routingKey;

    public void sendEvent(UserActivityEvent event) {
        log.info("Sending event to RabbitMQ: {}", event);
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
    }
}
