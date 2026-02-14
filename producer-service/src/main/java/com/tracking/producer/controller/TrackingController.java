package com.tracking.producer.controller;

import com.tracking.producer.dto.UserActivityEvent;
import com.tracking.producer.service.EventProducerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class TrackingController {

    private final EventProducerService producerService;

    @PostMapping("/track")
    public ResponseEntity<String> trackEvent(@Valid @RequestBody UserActivityEvent event) {
        producerService.sendEvent(event);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Event received and enqueued");
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Producer Service is UP");
    }
}
