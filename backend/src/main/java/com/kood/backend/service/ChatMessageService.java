// package com.kood.backend.service;

// import java.util.Optional;

// import org.springframework.stereotype.Service;

// import com.kood.backend.dto.ChatMessageDTO;
// import com.kood.backend.entity.ChatMessage;
// import com.kood.backend.exceptions.BadRequestException;
// import com.kood.backend.exceptions.NotFoundException;
// import com.kood.backend.mapper.ChatMessageMapper;
// import com.kood.backend.repository.ChatMessageRepository;
// import com.kood.backend.service.HelperMethods.DateUtilities;

// import jakarta.transaction.Transactional;

// @Service
// public class ChatMessageService {

//     private final ChatMessageRepository ChatMessageRepository;

//     public ChatMessageService(ChatMessageRepository ChatMessageRepository) {
//         this.ChatMessageRepository = ChatMessageRepository;
//     }

//     // Create
//     public ChatMessage createChatMessage(ChatMessageDTO newChatMessage) {
//         System.err.println("Creating chat message");
//         if (newChatMessage != null) {
//             System.err.println("incoming Message is not null, creating entity");
//             ChatMessage createdChatMessage = new ChatMessage();
//             createdChatMessage.setSender(newChatMessage.getSender());
//             createdChatMessage.setReceiver(newChatMessage.getReceiver());
//             createdChatMessage.setContent(newChatMessage.getContent());
//             createdChatMessage.setTimestamp(DateUtilities.convertToLocalDateTime(newChatMessage.getTimestamp()));
//             ChatMessageRepository.save(createdChatMessage);
//             return createdChatMessage;
//         } else {
//             throw new NotFoundException("ChatMessage is null or missing, please add a valid <String> in your request");
//         }
//     }

//     // Retrieve
//     public ChatMessageDTO getChatMessageById(Long id) {
//         Optional<ChatMessage> existingChatMessage = ChatMessageRepository.findById(id);
//         if (existingChatMessage.isPresent()) {
//             ChatMessageDTO foundChatMessageDTO = ChatMessageMapper.toDTO(existingChatMessage.get());
//             return foundChatMessageDTO;
//         }
//         throw new BadRequestException("ChatMessage with the id: " + id + "not found.");
//     }

//     // public Set<ChatMessage> getAllChatMessagesOfUse() {
//     // }

//     // Update

//     @Transactional
//     public ChatMessageDTO updateChatMessage(ChatMessageDTO incomingChatMessage) {
//         if (incomingChatMessage.getId() != null) {
//             Optional<ChatMessage> existingChatMessage = ChatMessageRepository.findById(incomingChatMessage.getId());
//             if (existingChatMessage.isPresent()) {
//                 ChatMessage updatedChatMessage = existingChatMessage.get();
//                 updatedChatMessage
//                         .setTimestamp(DateUtilities.convertToLocalDateTime(incomingChatMessage.getTimestamp()));
//                 ChatMessageRepository.save(updatedChatMessage);
//                 return ChatMessageMapper.toDTO(updatedChatMessage);
//             } else {
//                 createChatMessage(incomingChatMessage);
//                 return incomingChatMessage;
//             }
//         } else {
//             createChatMessage(incomingChatMessage);
//             return incomingChatMessage;
//         }
//     }

//     // Delete
//     public void deleteChatMessageById(Long id) {
//         if (ChatMessageRepository.existsById(id)) {
//             ChatMessageRepository.deleteById(id);
//         } else {
//             throw new NotFoundException("No ChatMessage found with the id: " + id);
//         }
//     }
// }

package com.kood.backend.service;

import com.kood.backend.dto.ChatDTOs.ChatMessageDTO;
import com.kood.backend.entity.ChatMessage;
import com.kood.backend.entity.Connection;
import com.kood.backend.entity.MessageStatus;
import com.kood.backend.repository.ChatMessageRepository;
import com.kood.backend.repository.ConnectionRepository;
import lombok.RequiredArgsConstructor;
import com.kood.backend.mapper.ChatMessageMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;
    private final ConnectionRepository connectionRepository;

    public ChatMessage sendMessage(ChatMessage message) {
        message.setTimestamp(LocalDateTime.now());
        message.setStatus(MessageStatus.SENT);

        // Update lastMessageTimestamp in the associated connection
        Connection connection = message.getConnection();
        connection.setLastMessageTimestamp(message.getTimestamp());
        connectionRepository.save(connection);

        return chatMessageRepository.save(message);
    }

    public Page<ChatMessage> getChatHistory(Connection connection, Pageable pageable) {
        return chatMessageRepository.findByConnectionOrderByTimestampDesc(connection, pageable);
    }

    public List<ChatMessage> getUnreadMessages(Connection connection, Long receiverId) {
        return chatMessageRepository.findByConnectionAndReceiverAndStatus(
                connection, receiverId, MessageStatus.SENT);
    }

    public void markMessagesAsRead(Connection connection, Long receiverId) {
        List<ChatMessage> unreadMessages = getUnreadMessages(connection, receiverId);
        unreadMessages.forEach(msg -> msg.setStatus(MessageStatus.READ));
        chatMessageRepository.saveAll(unreadMessages);
    }

    public Long countUnreadMessages(Long userId) {
        return chatMessageRepository.countByReceiverAndStatus(userId, MessageStatus.SENT);
    }

    public String getLastMessagePreview(Long connectionId, Long currentUserId) {
        return chatMessageRepository.findTopByConnectionIdOrderByTimestampDesc(connectionId)
                .map(message -> {
                    boolean sentByCurrentUser = message.getSender().equals(currentUserId);
                    String prefix = sentByCurrentUser ? "You: " : "Them: "; // or use usernames if you have access
                    return prefix + message.getContent();
                })
                .orElse("No messages yet");
    }

    public Long countUnreadMessagesInConnection(Connection connection, Long receiverId) {
        return chatMessageRepository.countByConnectionAndReceiverAndStatus(
                connection,
                receiverId,
                MessageStatus.SENT);
    }

    // ChatMessageDTO response = ChatMessageMapper.toDTO(savedMessage);

    // ChatMessage message = ChatMapper.fromDTO(dto);
    // message.setConnection(connectionService.findById(dto.getConnectionId()).orElseThrow(...));
}
