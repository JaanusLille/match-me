package com.kood.backend.service;

import com.kood.backend.entity.Connection;
import com.kood.backend.entity.ConnectionStatus;
import com.kood.backend.repository.ConnectionRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConnectionServiceImpl implements ConnectionService {

    private final ConnectionRepository connectionRepository;



    // --------------------------------------------------------------------------------------------------------------

    // CREATE:

    @Override
    public Connection createConnection(Long senderId, Long receiverId) {

        // Prevent duplicate friend requests.
        if (connectionRepository.findBySenderAndReceiver(senderId, receiverId).isPresent()) {
            throw new IllegalStateException("Friend request already sent");
        }
        if (connectionRepository.findBySenderAndReceiver(receiverId, senderId).isPresent()) {
            throw new IllegalStateException("This user has already sent you a request");
        }

        // Create a new pending connection and save it.
        Connection connection = new Connection();


        // System.out.println("-------------------------------------");
        // System.out.println("senderId: ");
        // System.out.println(senderId);
        // System.out.println("-------------------------------------");
        // System.out.println("receiverId: ");
        // System.out.println(receiverId);
        // System.out.println("-------------------------------------");



        connection.setSender(senderId);
        connection.setReceiver(receiverId);
        connection.setCreatedAt(Instant.now());
        connection.setLastMessageTimestamp(null);
        connection.setNumberOfMessages(0);
        connection.setStatus(ConnectionStatus.PENDING);
        Connection saved = connectionRepository.save(connection);

        return saved;
    }

    // :CREATE

    // --------------------------------------------------------------------------------------------------------------
    // GET

    @Override
    public List<Connection> getAllConnections(Long userId) {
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

        return all;
    }

    @Override
    public List<Connection> getConnectionsByStatus(Long userId, ConnectionStatus status) {
        
        List<Connection> A1 = connectionRepository.findByReceiverAndStatus(userId, status);
        List<Connection> A2 = connectionRepository.findBySenderAndStatus(userId, status);

        // Combine both lists
        List<Connection> all = new ArrayList<>();
        all.addAll(A1);
        all.addAll(A2);

        all.sort(Comparator.comparing(Connection::getCreatedAt));

        // Return all connections for the user filtered by status.
        return all;
    }

    // Incoming  connections: status is PENDING, and userId is reciever
    public List<Connection> getAllIncomingConnections(Long userId) {
        List<Connection> A1 = connectionRepository.findByReceiverAndStatus(userId, ConnectionStatus.PENDING);
        return A1;
    }

    // Outgoing  connections: status is PENDING, and userId is sender
    public List<Connection> getAllOutgoingConnections(Long userId) {
        List<Connection> A1 = connectionRepository.findBySenderAndStatus(userId, ConnectionStatus.PENDING);
        return A1;
    }

    // :GET

    // --------------------------------------------------------------------------------------------------------------


    @Override
    public Connection acceptConnection(Long userId, Long connectionId) {
        // Find the connection or throw if not found.
        Connection connection = connectionRepository.findById(connectionId)
                .orElseThrow(EntityNotFoundException::new);

        // Only the receiver can accept this request.
        if (!connection.getReceiver().equals(userId)) {
            throw new SecurityException("Only the receiver can accept this request");
        }

        // Update status to accepted and save.
        connection.setStatus(ConnectionStatus.ACCEPTED);
        return connectionRepository.save(connection);
    }

    @Override
    public Connection blockConnection(Long userId, Long connectionId) {
        // Retrieve the connection or fail.
        Connection connection = connectionRepository.findById(connectionId)
                .orElseThrow(EntityNotFoundException::new);

        // Only participants of the connection can block the other user.
        if (!connection.getReceiver().equals(userId) &&
            !connection.getSender().equals(userId)) {
            throw new SecurityException("Only involved users can block the connection");
        }

        // Set status to rejected.
        connection.setStatus(ConnectionStatus.REJECTED);
        return connectionRepository.save(connection);
    }

    public Connection rejectConnection(Long userId, Long connectionId)  {
        // Retrieve the connection or fail.
        Connection connection = connectionRepository.findById(connectionId)
                .orElseThrow(EntityNotFoundException::new);

        // Only the receiver can reject this request.
        if (!connection.getReceiver().equals(userId)) {
            throw new SecurityException("Only the receiver can accept this request");
        }

        // Set status to rejected.
        connection.setStatus(ConnectionStatus.REJECTED);
        return connectionRepository.save(connection);
    }





    @Override
    public void deleteConnectionIfNoMessages(Long userId, Long connectionId) {
        // Get the connection.
        Connection connection = connectionRepository.findById(connectionId)
                .orElseThrow(EntityNotFoundException::new);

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
    public void forceDeleteConnection(Long userId, Long connectionId) {
        // Retrieve the connection.
        Connection connection = connectionRepository.findById(connectionId)
                .orElseThrow(EntityNotFoundException::new);

        // Ensure user is one of the two participants.
        if (!isUserInConnection(userId, connection)) {
            throw new SecurityException("User not authorized to delete this connection");
        }

        // First delete all associated messages.

        // chatMessageRepository.deleteAllByConnection(connection);                                                // this will delete all messages in this connection

        // Then delete the connection itself.
        connectionRepository.delete(connection);                                                                // this will delete the connection itself
    }

    @Override
    public Connection getExistingAcceptedConnection(Long senderId, Long receiverId) {
        return connectionRepository.findByAcceptedParticipants(senderId, receiverId)
                .orElseThrow(() -> new EntityNotFoundException("No accepted connection found between users"));
    }

    @Override
    public Connection getConnectionById(Long connectionId) {
        return connectionRepository.findById(connectionId)
                .orElseThrow(() -> new EntityNotFoundException("Connection not found with ID: " + connectionId));
    }

    // Helper method to check if a user is part of a given connection.
    private boolean isUserInConnection(Long userId, Connection connection) {
        return connection.getReceiver().equals(userId) ||
               connection.getSender().equals(userId);
    }
}