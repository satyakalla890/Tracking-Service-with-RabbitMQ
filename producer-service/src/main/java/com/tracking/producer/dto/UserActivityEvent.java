package com.tracking.producer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
    @NotNull(message = "user_id is required")
    private Integer user_id;

    @NotBlank(message = "event_type is required")
    private String event_type;

    @NotNull(message = "timestamp is required")
    private LocalDateTime timestamp;

    @NotNull(message = "metadata is required")
    private Map<String, Object> metadata;
}
