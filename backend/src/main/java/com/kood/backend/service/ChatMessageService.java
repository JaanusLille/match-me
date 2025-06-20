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
        // THIS MUST BE TWEAKED, WHEN WE CAN BETTER DETERMINE THE MESSAGE STATUS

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

}
