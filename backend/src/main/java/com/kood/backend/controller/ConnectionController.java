package com.kood.backend.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.kood.backend.security.UserDetailsImpl;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kood.backend.dto.FriendConnectionDTO;
import com.kood.backend.entity.Connection;
import com.kood.backend.entity.ConnectionStatus;
import com.kood.backend.service.ConnectionService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/connections")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class ConnectionController {

    private final ConnectionService connectionService;

    // --------------------------------------------------------------------------------------------------------------

    // CREATE: 

    // Endpoint to create a new connection (friend request) from the logged-in user to a receiver
    @PostMapping("/create/{receiverId}")
    public ResponseEntity<Connection> create(@AuthenticationPrincipal UserDetailsImpl sender,
                                             @PathVariable Long receiverId) {
        return ResponseEntity.ok(connectionService.createConnection(sender.getId(), receiverId));
    }

    // --------------------------------------------------------------------------------------------------------------

    // GET: 

    // Get all connections involving the logged-in user
    // This is the equivalent of a friendship liszt
    @GetMapping("/all")
    public ResponseEntity<List<Connection>> getAll(@AuthenticationPrincipal UserDetailsImpl user) {
        return ResponseEntity.ok(connectionService.getAllConnections(user.getId()));
    }

    // A Liszt to return Friends for Chat window
    @GetMapping("/friend-liszt")
    public ResponseEntity<List<FriendConnectionDTO>> getFriendConnections(@AuthenticationPrincipal UserDetailsImpl user) {
        List<Connection> acceptedConnections = connectionService.getConnectionsByStatus(user.getId(), ConnectionStatus.ACCEPTED);
        List<FriendConnectionDTO> dtoLiszt = acceptedConnections.stream().map(connection -> new FriendConnectionDTO(connection, user.getId())).toList();
        return ResponseEntity.ok(dtoLiszt);
    }


    // Get all accepted connections for the logged-in user
    @GetMapping("/accepted")
    public ResponseEntity<List<Connection>> getAllAccepted(@AuthenticationPrincipal UserDetailsImpl user) {
        return ResponseEntity.ok(connectionService.getConnectionsByStatus(user.getId(), ConnectionStatus.ACCEPTED));
    }

    // Get all pending connections for the logged-in user
    @GetMapping("/pending")
    public ResponseEntity<List<Connection>> getAllPending(@AuthenticationPrincipal UserDetailsImpl user) {
        return ResponseEntity.ok(connectionService.getConnectionsByStatus(user.getId(), ConnectionStatus.PENDING));
    }

    // Get all blocked connections for the logged-in user
    @GetMapping("/blocked")
    public ResponseEntity<List<Connection>> getAllBlocked(@AuthenticationPrincipal UserDetailsImpl user) {
        return ResponseEntity.ok(connectionService.getConnectionsByStatus(user.getId(), ConnectionStatus.BLOCKED));
    }

    // Get all rejected connections for the logged-in user
    @GetMapping("/rejected")
    public ResponseEntity<List<Connection>> getAllRejected(@AuthenticationPrincipal UserDetailsImpl user) {
        return ResponseEntity.ok(connectionService.getConnectionsByStatus(user.getId(), ConnectionStatus.REJECTED));
    }

    // INCOMING
    @GetMapping("/incoming")
    public ResponseEntity<List<Connection>> getAllIncoming(@AuthenticationPrincipal UserDetailsImpl user) {
        return ResponseEntity.ok(connectionService.getAllIncomingConnections(user.getId()));
    }

    // OUTGOING
    @GetMapping("/outgoing")
    public ResponseEntity<List<Connection>> getAllOutgoing(@AuthenticationPrincipal UserDetailsImpl user) {
        return ResponseEntity.ok(connectionService.getAllOutgoingConnections(user.getId()));
    }

    // --------------------------------------------------------------------------------------------------------------

    // POST: 

    // Accept a friend request if the logged-in user is the receiver of the connection
    @PostMapping("/{connectionId}/accept")
    public ResponseEntity<Connection> accept(@AuthenticationPrincipal UserDetailsImpl user,
                                             @PathVariable Long connectionId) {
        return ResponseEntity.ok(connectionService.acceptConnection(user.getId(), connectionId));
    }

    // Block a user in a connection if the logged-in user is part of that connection
    @PostMapping("/{connectionId}/block")
    public ResponseEntity<Connection> block(@AuthenticationPrincipal UserDetailsImpl user,
                                            @PathVariable Long connectionId) {
        return ResponseEntity.ok(connectionService.blockConnection(user.getId(), connectionId));
    }

    // Reject a user in a connection if the logged-in user is part of that connection
    @PostMapping("/{connectionId}/reject")
    public ResponseEntity<Connection> reject(@AuthenticationPrincipal UserDetailsImpl user,
                                            @PathVariable Long connectionId) {
        return ResponseEntity.ok(connectionService.rejectConnection(user.getId(), connectionId));
    }

    // --------------------------------------------------------------------------------------------------------------

    // Delete a connection only if there are no associated messages
    @DeleteMapping("/{connectionId}")
    public ResponseEntity<?> deleteIfNoMessages(@AuthenticationPrincipal UserDetailsImpl user,
                                                @PathVariable Long connectionId) {
        connectionService.deleteConnectionIfNoMessages(user.getId(), connectionId);
        return ResponseEntity.noContent().build();
    }

    // Force delete a connection along with its messages
    @DeleteMapping("/{connectionId}/force")
    public ResponseEntity<?> forceDelete(@AuthenticationPrincipal UserDetailsImpl user,
                                         @PathVariable Long connectionId) {
        connectionService.forceDeleteConnection(user.getId(), connectionId);
        return ResponseEntity.noContent().build();
    }

    // --------------------------------------------------------------------------------------------------------------
}
