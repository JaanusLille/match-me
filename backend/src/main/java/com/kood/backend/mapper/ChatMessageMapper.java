package com.kood.backend.mapper;

import com.kood.backend.dto.ChatMessageDTO;
import com.kood.backend.entity.ChatMessage;

public class ChatMessageMapper {
    public static ChatMessageDTO toDTO(ChatMessage chatMessage) {
        if (chatMessage == null) {
            return null;
        }
        return ChatMessageDTO.builder()
                .id(chatMessage.getId())
                .user1(chatMessage.getUser1())
                .user2(chatMessage.getUser2())
                .content(chatMessage.getContent())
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
        chatMessage.setUser1(chatMessageDTO.getUser1());
        chatMessage.setUser2(chatMessage.getUser2());
        chatMessage.setContent(chatMessageDTO.getContent());
        return chatMessage;
    }
}
