package com.kood.backend.service;

import com.kood.backend.entity.Connection;
import com.kood.backend.repository.ConnectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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
                    connection.setCreatedAt(LocalDateTime.now());
                    connection.setLastMessageTimestamp(LocalDateTime.now());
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
}
