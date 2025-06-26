package com.kood.backend.dto;

import java.time.Instant;

import com.kood.backend.entity.Connection;
import com.kood.backend.entity.ConnectionStatus;

import lombok.Data;

@Data
public class ConnectionDTO {

    private Long id;
    private Long senderId;
    private Long receiverId;
    private Instant createdAt;
    private int numberOfMessages;
    private ConnectionStatus status;

    public ConnectionDTO(Connection connection) {
        this.id = connection.getId();
        this.senderId = connection.getSender();
        this.receiverId = connection.getReceiver();
        this.createdAt = connection.getCreatedAt();
        this.numberOfMessages = connection.getNumberOfMessages();
        this.status = connection.getStatus();
    }
}
