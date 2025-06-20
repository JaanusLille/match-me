package com.kood.backend.mapper;

import com.kood.backend.dto.ChatDTOs.ChatMessageDTO;
import com.kood.backend.entity.ChatMessage;

import java.time.format.DateTimeFormatter;

public class ChatMessageMapper {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public static ChatMessageDTO toDTO(ChatMessage message) {
        return ChatMessageDTO.builder()
                .id(message.getId())
                .connectionId(message.getConnection().getId())
                .sender(message.getSender())
                .receiver(message.getReceiver())
                .content(message.getContent())
                .status(message.getStatus().name())
                .timestamp(message.getTimestamp().format(FORMATTER))
                .build();
    }

    public static ChatMessage fromDTO(ChatMessageDTO dto) {
        ChatMessage message = new ChatMessage();
        message.setId(dto.getId());
        message.setSender(dto.getSender());
        message.setReceiver(dto.getReceiver());
        message.setContent(dto.getContent());
        // Connection must be injected manually based on dto.getConnectionId()
        return message;
    }
}
