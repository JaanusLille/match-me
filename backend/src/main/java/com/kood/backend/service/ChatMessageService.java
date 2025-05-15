package com.kood.backend.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.ChatMessage;
import com.kood.backend.repository.ChatMessageRepository;

@Service
public class ChatMessageService {

    private final ChatMessageRepository ChatMessageRepository;

    public ChatMessageService(ChatMessageRepository ChatMessageRepository) {
        this.ChatMessageRepository = ChatMessageRepository;
    }

    public void saveChatMessageEntity(UserDTO userData) {
        Optional<ChatMessage> existingChatMessage = ChatMessageRepository.findById(userData.getId()); //
        ChatMessage updatedChatMessage = existingChatMessage.get();
        ChatMessageRepository.save(updatedChatMessage);
    }
}
