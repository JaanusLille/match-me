package com.kood.backend.service;

import com.kood.backend.entity.ConnectionEntities.Connection;
import com.kood.backend.entity.ConnectionEntities.ConnectionStatus;
import com.kood.backend.repository.ChatMessageRepository;
import com.kood.backend.repository.ConnectionRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class ConnectionServiceImpl implements ConnectionService {

    private final ConnectionRepository connectionRepository;
    private final ChatMessageRepository chatMessageRepository;

    // --------------------------------------------------------------------------------------------------------------

    // CREATE

    @Override
    public Connection createConnection(Long senderId, Long receiverId) {

        if (receiverId.equals(senderId)) {
            throw new IllegalArgumentException("You cannot create a connection with yourself.");
        }
        // Prevent duplicate friend requests.
        if (connectionRepository.findBySenderAndReceiver(senderId, receiverId).isPresent()) {
            throw new IllegalStateException("Friend request already sent");
        }
        if (connectionRepository.findBySenderAndReceiver(receiverId, senderId).isPresent()) {
            throw new IllegalStateException("This user has already sent you a request");
        }

        // Create a new pending connection and save it.
        Connection connection = new Connection();

        connection.setSender(senderId);
        connection.setReceiver(receiverId);
        connection.setCreatedAt(Instant.now());
        connection.setLastMessageTimestamp(null);
        connection.setNumberOfMessages(0);
        connection.setSenderStatus(ConnectionStatus.PENDING);
        connection.setReceiverStatus(ConnectionStatus.PENDING);
        Connection saved = connectionRepository.save(connection);

        return saved;
    }

    // --------------------------------------------------------------------------------------------------------------
    // GET
    @Override
    public Connection getConnection(Long meId, Long userId) {
        Connection connection = connectionRepository.findBySenderAndReceiver(meId, userId)
                .or(() -> connectionRepository.findBySenderAndReceiver(userId, meId))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Connection does not exist between these users, unable to proceed."));

        return connection;
    }
    // Get all connections of logged-in user
    // Regardless of status

    @Override
    public ArrayList<Long> getAllConnections(Long userId) {
        // Fetch all where user is the sender
        List<Connection> sent = connectionRepository.findAllBySender(userId);
        // Fetch all where user is the receiver
        List<Connection> received = connectionRepository.findAllByReceiver(userId);

        // Combine both lists
        List<Connection> all = new ArrayList<>();
        all.addAll(sent);
        all.addAll(received);

        // Sort by createdAt ascending (oldest first)
        all.sort(Comparator.comparing(Connection::getCreatedAt));

        List<Long> otherUserIds = new ArrayList<>();

        // Iterate through all connections
        for (Connection connection : all) {
            // Exclude the userId and add the other user (either sender or receiver)
            if (connection.getSender() != userId) {
                otherUserIds.add(connection.getSender());
            }
            if (connection.getReceiver() != userId) {
                otherUserIds.add(connection.getReceiver());
            }
        }

        // Remove duplicates if necessary
        Set<Long> uniqueUserIds = new HashSet<>(otherUserIds);

        // Return the unique user IDs
        return new ArrayList<>(uniqueUserIds);
    }

    @Override
    public ArrayList<Long> getConnections(Long userId) {
        // Get all connections of logged-in user, that have specified status
        List<Connection> acceptedConnections = getConnectionsByStatus(userId,
                ConnectionStatus.ACCEPTED, true);
        List<Connection> blockedConnections = getConnectionsByStatus(userId,
                ConnectionStatus.BLOCKED, true);
        List<Connection> connections = new ArrayList<>();
        connections.addAll(acceptedConnections);
        connections.addAll(blockedConnections);

        ArrayList<Long> otherUserIdsList = new ArrayList<>();

        for (Connection conn : connections) {
            if (conn.getReceiver().equals(userId)) {
                otherUserIdsList.add(conn.getSender());
            } else if (conn.getSender().equals(userId)) {
                otherUserIdsList.add(conn.getReceiver());
            }
        }
        return otherUserIdsList;
    }

    @Override
    public List<Connection> getConnectionsByStatus(Long userId, ConnectionStatus status, boolean acceptedView) {
        List<Connection> result = new ArrayList<>();
        if (acceptedView) {
            result.addAll(connectionRepository.findByReceiverAndReceiverStatus(userId, status));
            result.addAll(connectionRepository.findBySenderAndSenderStatus(userId, status));
        } else {
            result.addAll(connectionRepository.findByReceiverAndReceiverStatus(userId, status));
        }

        result.removeIf(conn -> conn.getSender().equals(userId) && conn.getReceiver().equals(userId));

        return result;
    }

    // Incoming connections: status is PENDING, and userId is receiver
    public List<Connection> getAllIncomingConnections(Long userId) {
        System.err.println("Fetching incoming connections for userId: " + userId);
        List<Connection> A1 = connectionRepository.findByReceiverAndReceiverStatus(userId, ConnectionStatus.PENDING);
        return A1;
    }

    // Outgoing connections: status is PENDING, and userId is sender
    public List<Connection> getAllOutgoingConnections(Long userId) {
        System.err.println("Fetching outgoing connections for userId: " + userId);
        List<Connection> A1 = connectionRepository.findBySenderAndSenderStatus(userId, ConnectionStatus.PENDING);
        return A1;
    }

    // :GET

    // --------------------------------------------------------------------------------------------------------------

    @Override
    public Connection acceptConnection(Long receiverId, Long senderId) {
        // Find the connection or throw if not found.
        Connection connection = connectionRepository.findBySenderAndReceiver(senderId, receiverId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No connection found where the user is receiver and pending"));

        // Only the receiver can accept this request.
        if (!connection.getReceiver().equals(receiverId)) {
            throw new SecurityException("Only the receiver can accept this request");
        }

        // Update status to accepted and save.
        connection.setSenderStatus(ConnectionStatus.ACCEPTED);
        connection.setReceiverStatus(ConnectionStatus.ACCEPTED);
        return connectionRepository.save(connection);
    }

    @Override
    public Connection unblockConnection(Long meId, Long userId) {
        Connection connection = connectionRepository.findBySenderAndReceiver(meId, userId)
                .or(() -> connectionRepository.findBySenderAndReceiver(userId, meId))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Connection does not exist between these users, unable to proceed."));

        if (connection.getSender().equals(meId)) {
            connection.setSenderStatus(ConnectionStatus.ACCEPTED);
        } else if (connection.getReceiver().equals(meId)) {
            connection.setReceiverStatus(ConnectionStatus.ACCEPTED);
        }
        return connectionRepository.save(connection);
    }

    public Connection rejectConnection(Long receiverId, Long senderId) {
        // Retrieve the connection or fail.
        Connection connection = connectionRepository.findBySenderAndReceiver(senderId, receiverId)
                .orElseThrow(EntityNotFoundException::new);

        // Only the receiver can reject this request.
        if (!connection.getReceiver().equals(receiverId)) {
            throw new SecurityException("Only the receiver can accept this request");
        }
        connection.setReceiverStatus(ConnectionStatus.REJECTED);
        connection.setSenderStatus(ConnectionStatus.REJECTED);
        // Set status to rejected.
        return connectionRepository.save(connection);
    }

    @Override
    public Connection blockConnection(Long meId, Long userId) {
        // Retrieve the connection or fail. // The connectionId here is actually the
        // userId, not the connectionId
        Connection connection = connectionRepository.findBySenderAndReceiver(meId, userId)
                .or(() -> connectionRepository.findBySenderAndReceiver(userId, meId))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Connection does not exist between these users, unable to proceed."));

        if (connection.getSender().equals(meId)) {
            connection.setSenderStatus(ConnectionStatus.BLOCKED);
            if (connection.getReceiverStatus() != ConnectionStatus.ACCEPTED) { // Skip if it is ACCEPTED
                connection.setReceiverStatus(ConnectionStatus.REJECTED);
            }
        } else if (connection.getReceiver().equals(meId)) {
            connection.setReceiverStatus(ConnectionStatus.BLOCKED);
            if (connection.getSenderStatus() != ConnectionStatus.ACCEPTED) { // Skip if it is ACCEPTED
                connection.setSenderStatus(ConnectionStatus.REJECTED);
            }
        }

        return connectionRepository.save(connection);
    }

    @Override
    public void deleteConnectionIfNoMessages(Long meId, Long userId) {
        // Get the connection.
        Connection connection = connectionRepository.findBySenderAndReceiver(meId, userId)
                .or(() -> connectionRepository.findBySenderAndReceiver(userId, meId))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Connection does not exist between these users, unable to proceed."));

        // Ensure the user is either requester or receiver.
        if (!isUserInConnection(userId, connection)) {
            throw new SecurityException("User not authorized to delete this connection");
        }
        // Check if there are any messages.
        int messageCount = connection.getNumberOfMessages();
        if (messageCount == 0) {
            // Delete only if there are no messages.
            connectionRepository.delete(connection);
        } else {
            throw new IllegalStateException("Connection has messages and cannot be deleted");
        }
    }

    @Override
    public void forceDeleteConnection(Long receiverId, Long senderId) {
        // Retrieve the connection.
        Connection existingConnection = connectionRepository.findBySenderAndReceiver(senderId, receiverId)
                .or(() -> connectionRepository.findBySenderAndReceiver(receiverId, senderId))
                .orElseThrow(() -> new EntityNotFoundException(
                        "Connection does not exist between these users, nothing to delete"));

        // Ensure user is one of the two participants.
        if (!isUserInConnection(receiverId, existingConnection)) {
            throw new SecurityException("User not authorized to delete this connection");
        }

        // First delete all associated messages.

        chatMessageRepository.deleteAllByConnection(existingConnection); // this will delete
        // all messages in this connection

        // Then delete the connection itself.
        connectionRepository.delete(existingConnection); // this will delete the connection itself
    }

    @Override
    public Connection getExistingAcceptedConnection(Long senderId, Long receiverId) {
        return connectionRepository.findByAcceptedParticipants(senderId, receiverId)
                .orElseThrow(() -> new EntityNotFoundException("No accepted connection found between users"));
    }

    @Override
    public Connection getConnectionById(Long connectionId) {
        return connectionRepository.findById(connectionId)
                .orElseThrow(() -> new EntityNotFoundException("No connection with the id: " + connectionId));
    }

    // Helper method to check if a user is part of a given connection.
    private boolean isUserInConnection(Long userId, Connection connection) {
        return connection.getReceiver().equals(userId) ||
                connection.getSender().equals(userId);
    }
}