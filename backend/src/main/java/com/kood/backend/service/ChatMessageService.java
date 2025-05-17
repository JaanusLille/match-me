package com.kood.backend.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kood.backend.dto.ChatMessageDTO;
import com.kood.backend.entity.ChatMessage;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.exceptions.NotFoundException;
import com.kood.backend.mapper.ChatMessageMapper;
import com.kood.backend.repository.ChatMessageRepository;
import jakarta.transaction.Transactional;

@Service
public class ChatMessageService {

    private final ChatMessageRepository ChatMessageRepository;

    public ChatMessageService(ChatMessageRepository ChatMessageRepository) {
        this.ChatMessageRepository = ChatMessageRepository;
    }

    // Create
    public void createChatMessage(ChatMessageDTO newChatMessage) {
        if (newChatMessage.getTimestamp() != null) {
            ChatMessage createdChatMessage = new ChatMessage();
            createdChatMessage.setContent(newChatMessage.getContent());
            createdChatMessage.setRecipientUsername(newChatMessage.getRecipientUsername());
            createdChatMessage.setSenderUsername(newChatMessage.getSenderUsername());
            ChatMessageRepository.save(createdChatMessage);
        } else {
            throw new NotFoundException("ChatMessage is null or missing, please add a valid <String> in your request");
        }
    }

    // Retrieve
    public ChatMessageDTO getChatMessageById(Long id) {
        Optional<ChatMessage> existingChatMessage = ChatMessageRepository.findById(id);
        if (existingChatMessage.isPresent()) {
            ChatMessageDTO foundChatMessageDTO = ChatMessageMapper.toDTO(existingChatMessage.get());
            return foundChatMessageDTO;
        }
        throw new BadRequestException("ChatMessage with the id: " + id + "not found.");
    }

    // public Set<ChatMessage> getAllChatMessagesOfUse() {
    // }

    // Update

    @Transactional
    public ChatMessageDTO updateChatMessage(ChatMessageDTO incomingChatMessage) {
        if (incomingChatMessage.getId() != null) {
            Optional<ChatMessage> existingChatMessage = ChatMessageRepository.findById(incomingChatMessage.getId());
            if (existingChatMessage.isPresent()) {
                ChatMessage updatedChatMessage = existingChatMessage.get();
                updatedChatMessage.setTimestamp(incomingChatMessage.getTimestamp());
                ChatMessageRepository.save(updatedChatMessage);
                return ChatMessageMapper.toDTO(updatedChatMessage);
            } else {
                createChatMessage(incomingChatMessage);
                return incomingChatMessage;
            }
        } else {
            createChatMessage(incomingChatMessage);
            return incomingChatMessage;
        }
    }

    // Delete
    public void deleteChatMessageById(Long id) {
        if (ChatMessageRepository.existsById(id)) {
            ChatMessageRepository.deleteById(id);
        } else {
            throw new NotFoundException("No ChatMessage found with the id: " + id);
        }
    }
}
