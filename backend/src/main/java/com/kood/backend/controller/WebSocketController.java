package com.kood.backend.controller;

import com.kood.backend.dto.ChatDTOs.ChatMessageDTO;
import com.kood.backend.dto.ChatDTOs.SendMessageDTO;
import com.kood.backend.dto.ChatDTOs.TypingStatus;
import com.kood.backend.dto.ConnectionDTOs.OnlineStatusCheck;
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
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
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

    private final Map<String, String> onlineUsers = new ConcurrentHashMap<>();

    @MessageMapping("/messages")
    public void handleMessage(SendMessageDTO dto, Principal principal) {
        System.out.println("handleMessage called: from " + principal.getName() + " to " + dto.getReceiverId()
                + " content: " + dto.getContent());
        Long senderId = Long.parseLong(principal.getName());
        Long receiverId = dto.getReceiverId();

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

    @Component
    public class PresenceEventListener {

        @EventListener
        public void handleSessionConnected(SessionConnectedEvent event) {
            if (event.getUser() == null || event.getUser().getName() == null) {
                System.out
                        .println("WebSocket CONNECTED: User or username is null — connection rejected or unauthorized");
                return; // skip adding to onlineUsers
            }

            Principal principal = event.getUser();
            System.out.println("SessionConnected: Principal name = " + principal.getName());
            if (principal == null || principal.getName() == null) {
                System.out.println("WebSocket CONNECTED: user/principal null, skipping");
                return;
            }
            String userId = principal.getName();
            String sessionId = (String) event.getMessage().getHeaders().get("simpSessionId");
            onlineUsers.put(userId, sessionId);
            System.out.println("WebSocket CONNECTED: userId=" + userId + ", sessionId=" + sessionId);
            broadcastOnlineUsers();
        }

        @EventListener
        public void handleSessionDisconnected(SessionDisconnectEvent event) {
            if (event.getUser() == null || event.getUser().getName() == null) {
                System.out
                        .println("WebSocket CONNECTED: User or username is null — connection rejected or unauthorized");
                return; // skip adding to onlineUsers
            }
            Principal principal = event.getUser();
            if (principal == null || principal.getName() == null) {
                System.out.println("WebSocket DISCONNECTED: user/principal null, skipping");
                return;
            }

            String userId = principal.getName();
            onlineUsers.remove(userId);
            System.out.println("WebSocket DISCONNECTED: userId=" + userId);
            broadcastOnlineUsers();
        }

        private void broadcastOnlineUsers() {
            System.out.println("Broadcasting online users to all clients...");
            messagingTemplate.convertAndSend("/topic/onlineUsers", onlineUsers);
        }
    }

    @MessageMapping("/typing")
    public void typingIndicator(@Payload TypingStatus typingStatus, Principal principal) {
        String receiverId = String.valueOf(typingStatus.getReceiverId());
        if (onlineUsers.containsKey(receiverId)) {
            messagingTemplate.convertAndSendToUser(receiverId, "/queue/typing", typingStatus);
        } else {
            System.out.println("No online user found for userId " + receiverId);
        }
    }

    @MessageMapping("/onlineStatus")
    public void handleOnlineStatusRequest(@Payload OnlineStatusCheck friendIds, Principal principal) {
        System.out.println("Received online status request for friendIds: " + friendIds);

        Map<String, Boolean> onlineStatusMap = new ConcurrentHashMap<>();

        if (friendIds.getFriendIds() == null || friendIds.getFriendIds().isEmpty()) {
            System.out.println("Error: No friend IDs to check!");
            return; // Handle empty list gracefully
        }
        for (String friendId : friendIds.getFriendIds()) {
            boolean isOnline = onlineUsers.containsKey(friendId);
            onlineStatusMap.put(friendId, isOnline);
        }

        System.out.println("Filtered online status of connected friends: " + onlineStatusMap);

        // Send the filtered online status back to the requesting user
        String currentUserId = principal.getName();
        messagingTemplate.convertAndSendToUser(currentUserId, "/queue/onlineStatusResponse", onlineStatusMap);

    }

}
