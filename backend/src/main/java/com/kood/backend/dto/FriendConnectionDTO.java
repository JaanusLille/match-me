package com.kood.backend.dto;

import java.time.Instant;

import com.kood.backend.entity.Connection;
import com.kood.backend.entity.ConnectionStatus;
import lombok.Data;

@Data
public class FriendConnectionDTO {
    private Long connectionId;
    private Long myId;
    private Long friendId;
    private Instant createdAt;
    private Instant lastMessageTimestamp;
    private int numberOfMessages;
    private ConnectionStatus status;

    public FriendConnectionDTO(Connection connection, Long loggedInUserId) {
        this.connectionId = connection.getId();
        this.myId = loggedInUserId;
        this.friendId = connection.getSender().equals(loggedInUserId)
            ? connection.getReceiver()
            : connection.getSender();
        this.createdAt = connection.getCreatedAt();
        this.lastMessageTimestamp = connection.getLastMessageTimestamp();
        this.numberOfMessages = connection.getNumberOfMessages();
        this.status = connection.getStatus();
    }
}
