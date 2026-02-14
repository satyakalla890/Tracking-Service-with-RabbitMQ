package com.tracking.consumer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserActivityEvent {
    private Integer user_id;
    private String event_type;
    private LocalDateTime timestamp;
    private Map<String, Object> metadata;
}
