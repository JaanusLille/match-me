package com.kood.backend.service;

import com.kood.backend.dto.ConnectionDTOs.ConnectionDTO;
import com.kood.backend.entity.Connection;
import com.kood.backend.entity.ConnectionStatus;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.exceptions.DuplicateResourceException;
import com.kood.backend.exceptions.NotFoundException;
import com.kood.backend.mapper.ConnectionMapper;
import com.kood.backend.repository.ConnectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ConnectionService {

    private final ConnectionRepository connectionRepository;

    public Optional<Connection> findConnection(Long userAId, Long userBId) {
        return connectionRepository.findBySenderAndReceiver(userAId, userBId)
                .or(() -> connectionRepository.findBySenderAndReceiver(userBId, userAId));
    }

    public Connection getOrCreateConnection(Long userAId, Long userBId) {
        return findConnection(userAId, userBId)
                .orElseGet(() -> {
                    Connection connection = new Connection();
                    connection.setSender(userAId);
                    connection.setReceiver(userBId);
                    connection.setCreatedAt(Instant.now());
                    connection.setLastMessageTimestamp(Instant.now());
                    return connectionRepository.save(connection);
                });
    }

    public Connection save(Connection connection) {
        return connectionRepository.save(connection);
    }

    public Optional<Connection> findById(Long id) {
        return connectionRepository.findById(id);
    }

    public List<Connection> findUserConnections(Long user) {
        return connectionRepository.findBySenderOrReceiverOrderByLastMessageTimestampDesc(user, user);
    }

    public Optional<Connection> findByUsers(Long sender, Long receiver) {
        Optional<Connection> direct = connectionRepository.findBySenderAndReceiver(sender, receiver);
        if (direct.isPresent())
            return direct;

        return connectionRepository.findBySenderAndReceiver(receiver, sender);
    }

    // Create
    public Connection createConnection(ConnectionDTO newConnection) {
        if (newConnection != null) {
            Optional<Connection> existingConnection = connectionRepository
                    .findBySenderAndReceiver(newConnection.getSender(), newConnection.getReceiver());
            if (existingConnection.isPresent()) {
                throw new DuplicateResourceException("A connection for user ids: " + newConnection.getSender() + " and "
                        + newConnection.getReceiver() + " already exists.");
            }
            Connection createdConnection = new Connection();
            createdConnection.setSender(newConnection.getSender());
            createdConnection.setReceiver(newConnection.getReceiver());
            // createdConnection.setCreatedAt(Instant.now()); this is done inside
            // the entity via PrePersist
            createdConnection.setLastMessageTimestamp(null);
            createdConnection.setStatus(ConnectionStatus.fromValue(newConnection.getStatus()));
            connectionRepository.save(createdConnection);
            return createdConnection;
        } else {
            throw new NotFoundException("Connection is null or missing, please add a valid <String> in your request");
        }
    }

    // Retrieve
    public ConnectionDTO getConnectionById(Long id) {
        Optional<Connection> existingConnection = connectionRepository.findById(id);
        if (existingConnection.isPresent()) {
            ConnectionDTO foundConnectionDTO = ConnectionMapper.toDTO(existingConnection.get());
            return foundConnectionDTO;
        }
        throw new BadRequestException("Connection with the id: " + id + "not found.");
    }

    // Update

    @Transactional
    public ConnectionDTO updateConnection(ConnectionDTO incomingConnection) {
        if (incomingConnection != null) {
            Optional<Connection> existingConnection = connectionRepository
                    .findBySenderAndReceiver(incomingConnection.getSender(), incomingConnection.getReceiver());
            if (existingConnection.isPresent()) {
                // need to check direction here? or since connections between users are always
                // unique only status changes
                Connection updatedConnection = existingConnection.get();
                updatedConnection.setStatus(ConnectionStatus.fromValue(incomingConnection.getStatus()));
                connectionRepository.save(updatedConnection);
                return ConnectionMapper.toDTO(updatedConnection);
            } else {
                Connection createdConnection = createConnection(incomingConnection);
                return ConnectionMapper.toDTO(createdConnection);
            }
        } else {
            throw new BadRequestException("Incoming connection data is null @updateConnection");
        }
    }

    // Delete
    public void deleteConnectionById(Long id) {
        if (connectionRepository.existsById(id)) {
            connectionRepository.deleteById(id);
        } else {
            throw new NotFoundException("No Connection found with the id: " + id);
        }
    }

}