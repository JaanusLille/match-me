package com.kood.backend.service;

import org.springframework.stereotype.Service;

import com.kood.backend.entity.ConnectionEntities.Connection;
import com.kood.backend.entity.ConnectionEntities.ConnectionStatus;

import java.util.List;

@Service
public interface ConnectionService {

    // Create a new connection between sender and receiver
    Connection createConnection(Long senderId, Long receiverId);

    // Retrieve all connections (any status) that involve the given user
    List<Long> getAllConnections(Long userId);

    List<Long> getConnections(Long userId);

    Connection getConnection(Long meId, Long userId);

    // Retrieve all connections with a specific status (e.g., PENDING, ACCEPTED) for
    // the given user
    List<Connection> getConnectionsByStatus(Long userId, ConnectionStatus status, boolean acceptedView);

    List<Connection> getAllIncomingConnections(Long userId);

    List<Connection> getAllOutgoingConnections(Long userId);

    Connection acceptConnection(Long userId, Long candidateId);

    Connection blockConnection(Long userId, Long candidateId);

    Connection unblockConnection(Long userId, Long candidateId);

    Connection rejectConnection(Long userId, Long candidateId);

    // Delete the connection only if it has no associated messages
    void deleteConnectionIfNoMessages(Long userId, Long candidateId);

    // Forcefully delete the connection and all its messages regardless of state
    void forceDeleteConnection(Long userId, Long candidateId);

    public Connection getExistingAcceptedConnection(Long senderId, Long receiverId);

    // Find a connection by its unique ID
    Connection getConnectionById(Long connectionId);
}
