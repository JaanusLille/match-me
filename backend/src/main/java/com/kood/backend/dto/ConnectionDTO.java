package com.kood.backend.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class ConnectionDTO {
    private Long id;

    private Long sender;

    private Long receiver;

    private Instant createdAt;

    private String status; // e.g., "active", "blocked", "pending"
}
