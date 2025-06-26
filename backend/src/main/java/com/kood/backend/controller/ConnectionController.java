package com.kood.backend.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kood.backend.dto.ConnectionDTOs.ConnectionDTO;
import com.kood.backend.dto.ConnectionDTOs.ConnectionDetailedDTO;
import com.kood.backend.entity.Connection;
import com.kood.backend.mapper.ConnectionMapper;
import com.kood.backend.security.UserDetailsImpl;
import com.kood.backend.service.ChatMessageService;
import com.kood.backend.service.ConnectionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/connection")
@RequiredArgsConstructor
public class ConnectionController {

    private final ConnectionService connectionService;
    private final ChatMessageService chatMessageService;

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createUserConnection(
            @AuthenticationPrincipal UserDetailsImpl userDetails, @RequestBody ConnectionDTO connectionData) {

        Map<String, Object> response = new HashMap<>();
        if (connectionData == null) {
            response.put("message", "Creating Connection failed - no connection data available");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        ConnectionDTO newConnection = ConnectionMapper.toDTO(connectionService.createConnection(connectionData));

        response.put("connection", newConnection);
        response.put("message", "Connection successfully created for user ids: " +
                connectionData.getSender() + "  /  " + connectionData.getReceiver() + " (sender/receiver)");
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getConnection(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long id) {
        ConnectionDTO retrievedConnection = connectionService.getConnectionById(id);
        Map<String, Object> response = new HashMap<>();
        response.put("connection", retrievedConnection);
        response.put("message", "Successfully retrieved <connection> with ID: " + id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/connections")
    public List<ConnectionDetailedDTO> getUserConnections(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Long userId = userDetails.getId();
        List<Connection> connections = connectionService.findUserConnections(userId);

        return connections.stream()
                .map(conn -> {
                    String preview = chatMessageService.getLastMessagePreview(conn.getId(),
                            userId);
                    Long unread = chatMessageService.countUnreadMessagesInConnection(conn,
                            userId);
                    return ConnectionMapper.toDetailedDTO(conn, preview, unread);
                })
                .collect(Collectors.toList());
    }

    @PatchMapping("/update")
    public ResponseEntity<Map<String, Object>> updateConnectionById(
            @AuthenticationPrincipal UserDetailsImpl userDetails, @RequestBody ConnectionDTO incomingConnection) {
        Map<String, Object> response = new HashMap<>();
        ConnectionDTO updatedConnection = connectionService.updateConnection(incomingConnection);
        response.put("connection", updatedConnection);
        response.put("message", "Connection updated successfully for users: " + incomingConnection.getSender() + "  /  "
                + incomingConnection.getReceiver() + " (sender/receiver)");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, Object>> deleteConnectionById(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        connectionService.deleteConnectionById(id);
        response.put("message", "Successfully deleted <connection> with ID: " + id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(response);
    }

}
