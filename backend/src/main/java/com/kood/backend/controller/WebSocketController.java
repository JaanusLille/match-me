package com.kood.backend.controller;

import com.kood.backend.dto.ChatDTOs.ChatMessageDTO;
import com.kood.backend.dto.ChatDTOs.SendMessageDTO;
import com.kood.backend.entity.ChatEntities.ChatMessage;
import com.kood.backend.entity.ConnectionEntities.Connection;
import com.kood.backend.mapper.ChatMessageMapper;
import com.kood.backend.service.ChatMessageService;
import com.kood.backend.service.ConnectionService;
import lombok.RequiredArgsConstructor;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;

import java.util.Map;

import org.springframework.messaging.Message;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class WebSocketController {

    private final ChatMessageService chatMessageService;
    private final ConnectionService connectionService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void handleMessage(SendMessageDTO dto, Message<?> message) {
        // Extract session attributes (set by JwtHandshakeInterceptor)
        SimpMessageHeaderAccessor accessor = SimpMessageHeaderAccessor.wrap(message);
        Long senderId = null;
        Map<String, Object> sessionAttributes = accessor.getSessionAttributes();

        if (sessionAttributes != null) {
            Object senderIdObject = sessionAttributes.get("userId");
            if (senderIdObject instanceof Long) {
                senderId = (Long) senderIdObject;
            } else if (senderIdObject instanceof Integer) {
                senderId = ((Integer) senderIdObject).longValue();
            }
        }
        if (senderId == null) {
            throw new RuntimeException("Unauthorized WebSocket session — missing userId");
        }

        Long receiverId = dto.getReceiver();

        Connection connection = connectionService
                .getExistingAcceptedConnection(senderId, receiverId);

        connection.setNumberOfMessages(connection.getNumberOfMessages() + 1);

        ChatMessage messageEntity = new ChatMessage();
        messageEntity.setSender(senderId);
        messageEntity.setReceiver(receiverId);
        messageEntity.setConnection(connection);
        messageEntity.setContent(dto.getContent());

        ChatMessage saved = chatMessageService.sendMessage(messageEntity);
        ChatMessageDTO response = ChatMessageMapper.toDTO(saved);

        messagingTemplate.convertAndSendToUser(receiverId.toString(), "/queue/messages", response);
        messagingTemplate.convertAndSendToUser(senderId.toString(), "/queue/messages", response);

    }

}
