package com.kood.backend.dto;

import java.time.LocalDateTime;

import com.kood.backend.entity.Connection;
import com.kood.backend.entity.User;

import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class ChatMessageDTO {

    private Long id;

    private Connection connection;

    private User user1;

    private User user2;

    @Lob
    private String content;

    private final LocalDateTime timestamp = LocalDateTime.now();

}