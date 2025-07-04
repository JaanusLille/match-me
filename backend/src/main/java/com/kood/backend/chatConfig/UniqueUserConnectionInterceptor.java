package com.kood.backend.chatConfig;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

@Component
public class UniqueUserConnectionInterceptor implements ChannelInterceptor {

    // Map userId -> sessionId
    private final Map<String, Set<String>> userSessionsMap = new ConcurrentHashMap<>();

    private static final int MAX_SESSIONS = 3;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null)
            return message;

        String command = accessor.getCommand() != null ? accessor.getCommand().name() : "";
        String userId = extractUserId(accessor);
        String sessionId = accessor.getSessionId();

        if ("CONNECT".equals(command)) {
            userId = extractUserId(accessor);
            sessionId = accessor.getSessionId();

            if (userId == null || sessionId == null) {
                // allow connection if can't identify user/session properly
                return message;
            }

            userSessionsMap.putIfAbsent(userId, ConcurrentHashMap.newKeySet());
            Set<String> sessions = userSessionsMap.get(userId);
            if (sessions.size() >= MAX_SESSIONS && !sessions.contains(sessionId)) {
                System.out.println("Max sessions reached for user " + userId + ", rejecting connection.");
                return null; // Reject connection
            }

            sessions.add(sessionId);
        } else if ("DISCONNECT".equals(command)) {
            if (userId != null && sessionId != null) {
                Set<String> sessions = userSessionsMap.get(userId);
                if (sessions != null) {
                    sessions.remove(sessionId);
                    if (sessions.isEmpty()) {
                        userSessionsMap.remove(userId);
                    }
                }
            }
        }

        return message;
    }

    private String extractUserId(SimpMessageHeaderAccessor accessor) {
        // Extract user id from Principal or headers (depends on your auth setup)
        if (accessor.getUser() != null) {
            return accessor.getUser().getName();
        }
        // Or extract from headers if applicable:
        // return accessor.getFirstNativeHeader("userId");
        return null;
    }
}
