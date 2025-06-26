package com.kood.backend.controller;

import com.kood.backend.dto.ChatDTOs.ChatMessageDTO;
import com.kood.backend.dto.ChatDTOs.SendMessageDTO;
import com.kood.backend.entity.ChatMessage;
import com.kood.backend.entity.Connection;
import com.kood.backend.entity.ConnectionStatus;
import com.kood.backend.mapper.ChatMessageMapper;
import com.kood.backend.service.ChatMessageService;
import com.kood.backend.service.ConnectionService;
import com.kood.backend.security.jwtconfig.JwtUtils;

import lombok.RequiredArgsConstructor;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class WebSocketController {

    private final ChatMessageService chatMessageService;
    private final ConnectionService connectionService;
    private final SimpMessagingTemplate messagingTemplate;
    private final JwtUtils jwtUtils;

    @MessageMapping("/chat.send")
    public void handleMessage(SendMessageDTO dto, Message<?> message) {
        // Extract session attributes (set by JwtHandshakeInterceptor)
        SimpMessageHeaderAccessor accessor = SimpMessageHeaderAccessor.wrap(message);
        Long senderId = (Long) accessor.getSessionAttributes().get("userId");

        if (senderId == null) {
            throw new RuntimeException("Unauthorized WebSocket session — missing userId");
        }

        Long receiverId = dto.getReceiver();

        // 1. Find or create a connection between sender and receiver
        Connection connection = connectionService
                .findByUsers(senderId, receiverId)
                .orElseGet(() -> {
                    Connection newConn = new Connection();
                    newConn.setSender(senderId);
                    newConn.setReceiver(receiverId);
                    newConn.setStatus(ConnectionStatus.ACCEPTED);
                    return connectionService.save(newConn);
                });

        // 2. Create and store the message
        ChatMessage messageEntity = new ChatMessage();
        messageEntity.setSender(senderId);
        messageEntity.setReceiver(receiverId);
        messageEntity.setConnection(connection);
        messageEntity.setContent(dto.getContent());

        ChatMessage saved = chatMessageService.sendMessage(messageEntity);
        ChatMessageDTO response = ChatMessageMapper.toDTO(saved);

        // 3. Send to both sender and receiver
        messagingTemplate.convertAndSendToUser(
                receiverId.toString(), "/queue/messages", response);
        messagingTemplate.convertAndSendToUser(
                senderId.toString(), "/queue/messages", response);
    }

}
