package com.kood.backend.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class ChatMessageDTO {

    private Long id;

    private String senderUsername;

    private String recipientUsername;

    private String content;

    private final LocalDateTime timestamp = LocalDateTime.now();

}