// package com.kood.backend.chatConfig;

// import org.springframework.messaging.Message;
// import org.springframework.messaging.MessageChannel;
// import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
// import org.springframework.messaging.support.ChannelInterceptor;
// import org.springframework.messaging.support.MessageHeaderAccessor;
// import org.springframework.stereotype.Component;

// import com.fasterxml.jackson.databind.JsonNode;
// import com.fasterxml.jackson.databind.ObjectMapper;

// import java.nio.charset.StandardCharsets;
// import java.util.Map;
// import java.util.concurrent.ConcurrentHashMap;

// @Component
// public class RateLimitingChannelInterceptor implements ChannelInterceptor {

// // Max allowed messages per session per interval
// private static final int MAX_MESSAGES = 5;
// private static final long INTERVAL_MS = 3000; // 3 seconds
// private static final long TYPING_INTERVAL_MS = 2000;

// private final Map<String, SessionRateLimiter> sessionLimits = new
// ConcurrentHashMap<>();
// // Key: senderId + ":" + receiverId, Value: timestamp of last typing event
// private final Map<String, Long> lastTypingEvents = new ConcurrentHashMap<>();

// @Override
// public Message<?> preSend(Message<?> message, MessageChannel channel) {
// SimpMessageHeaderAccessor accessor =
// MessageHeaderAccessor.getAccessor(message,
// SimpMessageHeaderAccessor.class);
// if (accessor == null) {
// return message;
// }

// String sessionId = accessor.getSessionId();
// if (sessionId == null) {
// return message;
// }

// SessionRateLimiter limiter = sessionLimits.computeIfAbsent(sessionId, id ->
// new SessionRateLimiter());
// if (!limiter.allowMessage()) {
// // Reject the message by returning null
// System.out.println("Rate limit exceeded for session: " + sessionId);
// return null;
// }
// // Only filter typing indicator messages (example destination filter)
// String destination = accessor.getDestination();
// if (destination != null && destination.startsWith("/queue/typing-user")) {
// // Extract senderId and receiverId from payload
// try {
// String payload = new String((byte[]) message.getPayload(),
// StandardCharsets.UTF_8);
// // Assuming payload is JSON:
// {"senderId":"104","receiverId":"101","typing":true}
// ObjectMapper mapper = new ObjectMapper();
// JsonNode jsonNode = mapper.readTree(payload);

// String senderId = jsonNode.get("senderId").asText();
// String receiverId = jsonNode.get("receiverId").asText();

// String key = senderId + ":" + receiverId;
// long now = System.currentTimeMillis();

// Long lastTime = lastTypingEvents.get(key);
// if (lastTime != null && (now - lastTime) < TYPING_INTERVAL_MS) {
// // Ignore this typing event — too soon after previous
// return null;
// }

// lastTypingEvents.put(key, now);
// } catch (Exception e) {
// // Parsing failed, just continue and send message
// e.printStackTrace();
// }
// }
// return message;
// }

// // Helper class to track message counts per session
// private static class SessionRateLimiter {
// private int messageCount = 0;
// private long windowStart = System.currentTimeMillis();

// synchronized boolean allowMessage() {
// long now = System.currentTimeMillis();
// if (now - windowStart > INTERVAL_MS) {
// // Reset the window
// windowStart = now;
// messageCount = 0;
// }
// messageCount++;
// return messageCount <= MAX_MESSAGES;
// }
// }
// }