package com.kood.backend.controller;

import com.kood.backend.dto.ChatDTOs.ChatMessageDTO;
import com.kood.backend.dto.ChatDTOs.SendMessageDTO;
import com.kood.backend.dto.ChatDTOs.TypingStatus;
import com.kood.backend.entity.ChatEntities.ChatMessage;
import com.kood.backend.entity.ConnectionEntities.Connection;
import com.kood.backend.mapper.ChatMessageMapper;
import com.kood.backend.service.ChatMessageService;
import com.kood.backend.service.ConnectionService;
import lombok.RequiredArgsConstructor;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.security.Principal;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Controller
@RequiredArgsConstructor
public class WebSocketController {

    private final ChatMessageService chatMessageService;
    private final ConnectionService connectionService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void handleMessage(SendMessageDTO dto, Principal principal) {
        Long senderId = Long.parseLong(principal.getName());
        Long receiverId = dto.getReceiver();

        Connection connection = connectionService
                .getExistingAcceptedConnection(senderId, receiverId);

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

    @MessageMapping("/chat.typing")
    public void typingIndicator(@Payload TypingStatus typingStatus, Principal principal) {
        messagingTemplate.convertAndSendToUser(
                typingStatus.getReceiverId(), "/queue/typing", typingStatus);
    }

    @Component
    public class PresenceEventListener {

        private final Set<String> onlineUsers = ConcurrentHashMap.newKeySet();

        @EventListener
        public void handleSessionConnected(SessionConnectedEvent event) {
            if (event.getUser() == null || event.getUser().getName() == null) {
                System.out
                        .println("WebSocket CONNECTED: User or username is null — connection rejected or unauthorized");
                return; // skip adding to onlineUsers
            }
            String userId = event.getUser().getName();
            onlineUsers.add(userId);
            System.out.println("WebSocket CONNECTED: " + event.getUser().getName());
            broadcastOnlineUsers();
        }

        @EventListener
        public void handleSessionDisconnected(SessionDisconnectEvent event) {
            if (event.getUser() == null || event.getUser().getName() == null) {
                System.out
                        .println("WebSocket CONNECTED: User or username is null — connection rejected or unauthorized");
                return; // skip adding to onlineUsers
            }
            String userId = event.getUser().getName();
            onlineUsers.remove(userId);
            System.out.println("WebSocket DISCONNECTED: " + event.getUser().getName());
            broadcastOnlineUsers();
        }

        private void broadcastOnlineUsers() {
            messagingTemplate.convertAndSend("/topic/onlineUsers", onlineUsers);
        }
    }
}
