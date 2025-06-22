package com.kood.backend.mapper;

import com.kood.backend.dto.ChatDTOs.ChatMessageDTO;
import com.kood.backend.entity.ChatMessage;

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

    public static ChatMessage toEntity(ChatMessageDTO chatMessageDTO) { //////////////////// This needs to be changed to
                                                                        //////////////////// something completely
                                                                        //////////////////// different I assume, doesn't
                                                                        //////////////////// seem right
        if (chatMessageDTO == null) {
            return null;
        }
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setId(chatMessageDTO.getId());
        chatMessage.setTimestamp(chatMessageDTO.getTimestamp());
        chatMessage.setSender(chatMessageDTO.getSender());
        chatMessage.setReceiver(chatMessage.getReceiver());
        chatMessage.setContent(chatMessageDTO.getContent());
        return chatMessage;
    }
}
