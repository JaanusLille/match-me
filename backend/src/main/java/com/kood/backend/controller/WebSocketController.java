package com.kood.backend.controller;

import com.kood.backend.dto.ChatDTOs.ChatMessageDTO;
import com.kood.backend.dto.ChatDTOs.SendMessageDTO;
import com.kood.backend.entity.ChatMessage;
import com.kood.backend.entity.Connection;
import com.kood.backend.mapper.ChatMessageMapper;
import com.kood.backend.service.ChatMessageService;
import com.kood.backend.service.ConnectionService;
import lombok.RequiredArgsConstructor;

// import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
// import org.springframework.messaging.simp.SimpMessageHeaderAccessor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
// import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Controller;
import com.kood.backend.security.jwtconfig.JwtUtils;

@Controller
@RequiredArgsConstructor
public class WebSocketController {

    @Autowired
    JwtUtils jwtUtils;

    private final ChatMessageService chatMessageService;
    private final ConnectionService connectionService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void handleMessage(SendMessageDTO dto) {
        Long senderId = dto.getSender();
        Long receiverId = dto.getReceiver();

        // 1. Check if a connection exists
        Connection connection = connectionService
                .findByUsers(senderId, receiverId)
                .orElseGet(() -> {
                    // 2. If not, create a new one
                    Connection newConn = new Connection();
                    newConn.setSender(senderId);
                    newConn.setReceiver(receiverId);
                    newConn.setStatus("active");
                    return connectionService.save(newConn);
                });

        // 3. Create and save message
        ChatMessage message = new ChatMessage();
        message.setSender(senderId);
        message.setReceiver(receiverId);
        message.setConnection(connection);
        message.setContent(dto.getContent());

        ChatMessage saved = chatMessageService.sendMessage(message);
        ChatMessageDTO response = ChatMessageMapper.toDTO(saved);

        // 4. Deliver to receiver and sender
        messagingTemplate.convertAndSendToUser(
                receiverId.toString(), "/queue/messages", response);
        messagingTemplate.convertAndSendToUser(
                senderId.toString(), "/queue/messages", response);
    }

}
