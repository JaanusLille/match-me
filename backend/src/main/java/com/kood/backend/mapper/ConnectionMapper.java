package com.kood.backend.mapper;

import com.kood.backend.dto.ConnectionDTOs.ConnectionDTO;
import com.kood.backend.dto.ConnectionDTOs.ConnectionDetailedDTO;
import com.kood.backend.entity.Connection;
import com.kood.backend.entity.ConnectionStatus;

public class ConnectionMapper {

    public static ConnectionDetailedDTO toDetailedDTO(Connection connection, String lastMessagePreview,
            Long unreadCount) {
        return ConnectionDetailedDTO.builder()
                .id(connection.getId())
                .sender(connection.getSender())
                .receiver(connection.getReceiver())
                .lastMessagePreview(lastMessagePreview)
                .lastMessageTimestamp(connection.getLastMessageTimestamp())
                .unreadCount(unreadCount)
                .status(connection.getStatus().getValue())
                .createdAt(connection.getCreatedAt())
                .build();
    }

    public static ConnectionDTO toDTO(Connection connection) {
        if (connection == null) {
            return null;
        }
        return ConnectionDTO.builder()
                .id(connection.getId())
                .sender(connection.getSender())
                .receiver(connection.getReceiver())
                .status(connection.getStatus().getValue())
                .build();
    }

    public static Connection toEntity(ConnectionDetailedDTO connectionDTO) {
        if (connectionDTO == null) {
            return null;
        }
        Connection connection = new Connection();
        connection.setId(connectionDTO.getId());
        connection.setSender(connectionDTO.getSender());
        connection.setReceiver(connectionDTO.getReceiver());
        connection.setLastMessageTimestamp(connectionDTO.getLastMessageTimestamp());
        connection.setStatus(ConnectionStatus.fromValue(connectionDTO.getStatus()));
        connection.setCreatedAt(connectionDTO.getCreatedAt());
        return connection;
    }

}