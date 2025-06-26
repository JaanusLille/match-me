package com.kood.backend.controller;

import com.kood.backend.dto.ChatDTOs.ChatMessageDTO;
import com.kood.backend.entity.Connection;
import com.kood.backend.mapper.ChatMessageMapper;
import com.kood.backend.service.ChatMessageService;
import com.kood.backend.service.ConnectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
// import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatMessageController {

    private final ChatMessageService chatMessageService;
    private final ConnectionService connectionService;

    // 1. Get list of all chat connections for current user

    // 2. Get chat history for a given connection (paginated)
    @GetMapping("/history")
    public Page<ChatMessageDTO> getChatHistory(
            @RequestParam Long connectionId,
            @RequestParam int page,
            @RequestParam int size) {

        Connection connection = connectionService.getConnectionById(connectionId);
                // .orElseThrow(() -> new RuntimeException("Connection not found"));

        return chatMessageService.getChatHistory(connection, PageRequest.of(page, size))
                .map(ChatMessageMapper::toDTO);
    }

    // 3. Mark all messages in a conversation as read
    @PostMapping("/read")
    public void markMessagesAsRead(@RequestParam Long connectionId, @RequestParam Long userId) {
        // @RequestParam Long userId asemele võib panna @AuthenticationPrincipal kui
        // kasutame Spring Security + JWT
        Connection connection = connectionService.getConnectionById(connectionId);
                // .orElseThrow(() -> new RuntimeException("Connection not found"));

        chatMessageService.markMessagesAsRead(connection, userId);
    }
}
