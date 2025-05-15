package com.kood.backend.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.Connection;
import com.kood.backend.repository.ConnectionRepository;

@Service
public class ConnectionService {

    private final ConnectionRepository ConnectionRepository;

    public ConnectionService(ConnectionRepository ConnectionRepository) {
        this.ConnectionRepository = ConnectionRepository;
    }

    public void saveConnectionEntity(UserDTO userData) {
        Optional<Connection> existingConnection = ConnectionRepository.findById(userData.getId()); //
        Connection updatedConnection = existingConnection.get();
        ConnectionRepository.save(updatedConnection);
    }

}
