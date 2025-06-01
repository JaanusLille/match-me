package com.kood.backend.dto;

import java.time.LocalDateTime;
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

    private LocalDateTime connectionDate;

    private String status; // e.g., "active", "blocked", "pending"
}
