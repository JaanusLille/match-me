package com.kood.backend.repository;

import com.kood.backend.entity.Connection;
import com.kood.backend.entity.ConnectionStatus;
import com.kood.backend.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ConnectionRepository extends JpaRepository<Connection, Long> {

    Optional<Connection> findBySenderAndReceiver(Long senderId, Long receiverId);

    // Find all connections where the user is the sender
    List<Connection> findAllBySender(Long senderId);

    // Find all connections where the user is the receiver
    List<Connection> findAllByReceiver(Long receiverId);

    List<Connection> findByReceiverAndReceiverStatus(Long receiver, ConnectionStatus status);

    List<Connection> findBySenderAndSenderStatus(Long sender, ConnectionStatus status);

    @Query("SELECT c FROM Connection c WHERE (c.sender = :user OR c.receiver = :user)")
    List<Connection> findAllBySenderOrReceiver(@Param("user") User user);

    // Find an accepted connection between two users regardless of sender/receiver
    // direction
    @Query("SELECT c FROM Connection c WHERE c.status = 'ACCEPTED' AND ((c.sender = :id1 AND c.receiver = :id2) OR (c.sender = :id2 AND c.receiver = :id1))")
    Optional<Connection> findByAcceptedParticipants(@Param("id1") Long id1, @Param("id2") Long id2);

}