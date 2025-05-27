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

    private Long senderId;

    private Long recipientId;

    private String content;

    private final LocalDateTime timestamp = LocalDateTime.now();

}