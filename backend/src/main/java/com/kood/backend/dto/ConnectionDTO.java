package com.kood.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.kood.backend.entity.ChatMessage;
import com.kood.backend.entity.User;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class ConnectionDTO {
    private Long id;

    private User user1;

    private User user2;

    private LocalDateTime connectionDate;

    private String status; // e.g., "active", "blocked", "pending"

    private List<ChatMessage> messages;
}
