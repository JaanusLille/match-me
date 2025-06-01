package com.kood.backend.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kood.backend.dto.ConnectionDTO;
import com.kood.backend.entity.Connection;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.exceptions.NotFoundException;
import com.kood.backend.mapper.ConnectionMapper;
import com.kood.backend.repository.ConnectionRepository;
import jakarta.transaction.Transactional;

@Service
public class ConnectionService {

    private final ConnectionRepository ConnectionRepository;

    public ConnectionService(ConnectionRepository ConnectionRepository) {
        this.ConnectionRepository = ConnectionRepository;
    }

    // Create
    public Connection createConnection(ConnectionDTO newConnection) {
        if (newConnection != null) {
            Connection createdConnection = new Connection();
            createdConnection.setSender(newConnection.getSender());
            createdConnection.setReceiver(newConnection.getReceiver());
            // createdConnection.setConnectionDate(LocalDateTime.now()); this is done inside
            // the entity via PrePersist
            createdConnection.setStatus(newConnection.getStatus());
            ConnectionRepository.save(createdConnection);
            return createdConnection;
        } else {
            throw new NotFoundException("Connection is null or missing, please add a valid <String> in your request");
        }
    }

    // Retrieve
    public ConnectionDTO getConnectionById(Long id) {
        Optional<Connection> existingConnection = ConnectionRepository.findById(id);
        if (existingConnection.isPresent()) {
            ConnectionDTO foundConnectionDTO = ConnectionMapper.toDTO(existingConnection.get());
            return foundConnectionDTO;
        }
        throw new BadRequestException("Connection with the id: " + id + "not found.");
    }

    // public Set<Connection> getAllConnectionsOfUse() {
    // }

    // Update

    @Transactional
    public ConnectionDTO updateConnection(ConnectionDTO incomingConnection) {
        if (incomingConnection.getId() != null) {
            Optional<Connection> existingConnection = ConnectionRepository.findById(incomingConnection.getId());
            if (existingConnection.isPresent()) {
                Connection updatedConnection = existingConnection.get();
                updatedConnection.setConnectionDate(incomingConnection.getConnectionDate());
                ConnectionRepository.save(updatedConnection);
                return ConnectionMapper.toDTO(updatedConnection);
            } else {
                createConnection(incomingConnection);
                return incomingConnection;
            }
        } else {
            createConnection(incomingConnection);
            return incomingConnection;
        }
    }

    // Delete
    public void deleteConnectionById(Long id) {
        if (ConnectionRepository.existsById(id)) {
            ConnectionRepository.deleteById(id);
        } else {
            throw new NotFoundException("No Connection found with the id: " + id);
        }
    }

}
