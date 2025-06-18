package com.kood.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kood.backend.entity.Connection;

public interface ConnectionRepository extends JpaRepository<Connection, Long> {
    // Find all connections where user is involved
    List<Connection> findBySenderOrReceiverOrderByLastMessageTimestampDesc(Long sender, Long receiver);

    // Check if a connection already exists between two users
    Optional<Connection> findBySenderAndReceiver(Long sender, Long receiver);

    Optional<Connection> findByReceiverAndSender(Long receiver, Long sender);
}
