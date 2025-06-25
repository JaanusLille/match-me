package com.kood.backend.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kood.backend.dto.ChatDTOs.ConnectionDTO;
import com.kood.backend.mapper.ConnectionMapper;
import com.kood.backend.service.ChatMessageService;
import com.kood.backend.service.ConnectionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/connection")
@RequiredArgsConstructor
public class ConnectionController {

    private final ConnectionService connectionService;
    private final ChatMessageService chatMessageService;

    @GetMapping("/connections")
    public List<ConnectionDTO> getUserConnections(@RequestParam Long userId) {
        // @RequestParam Long userId asemele võib panna @AuthenticationPrincipal kui
        // kasutame Spring Security + JWT
        var connections = connectionService.findUserConnections(userId);

        return connections.stream()
                .map(conn -> {
                    String preview = chatMessageService.getLastMessagePreview(conn.getId(), userId);
                    Long unread = chatMessageService.countUnreadMessagesInConnection(conn, userId);
                    return ConnectionMapper.toDTO(conn, preview, unread);
                })
                .collect(Collectors.toList());
    }
}
