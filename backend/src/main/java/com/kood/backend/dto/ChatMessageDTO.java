package com.kood.backend.dto;

import java.time.LocalDateTime;

import com.kood.backend.entity.Connection;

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

    private Long sender;

    private Long receiver;

    @Lob
    private String content;

    private final String timestamp;

}