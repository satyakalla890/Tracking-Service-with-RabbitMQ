package com.tracking.producer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tracking.producer.dto.UserActivityEvent;
import com.tracking.producer.service.EventProducerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TrackingController.class)
public class TrackingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventProducerService producerService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void trackEvent_ShouldReturnAccepted() throws Exception {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("page_url", "/home");

        UserActivityEvent event = UserActivityEvent.builder()
                .user_id(123)
                .event_type("page_view")
                .timestamp(LocalDateTime.now())
                .metadata(metadata)
                .build();

        doNothing().when(producerService).sendEvent(any(UserActivityEvent.class));

        mockMvc.perform(post("/api/v1/events/track")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(event)))
                .andExpect(status().isAccepted());
    }

    @Test
    public void trackEvent_ShouldReturnBadRequest_WhenInvalidPayload() throws Exception {
        UserActivityEvent event = UserActivityEvent.builder()
                .user_id(null) // Invalid
                .event_type("") // Invalid
                .build();

        mockMvc.perform(post("/api/v1/events/track")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(event)))
                .andExpect(status().isBadRequest());
    }
}
