package com.kood.backend.mapper;

import com.kood.backend.dto.ConnectionDTO;
import com.kood.backend.entity.Connection;

public class ConnectionMapper {
    public static ConnectionDTO toDTO(Connection connection) {
        if (connection == null) {
            return null;
        }
        return ConnectionDTO.builder()
                .id(connection.getId())
                .timestamp(connection.getTimestamp())
                .build();
    }

    public static Connection toEntity(ConnectionDTO connectionDTO) {
        if (connectionDTO == null) {
            return null;
        }
        Connection connection = new Connection();
        connection.setId(connectionDTO.getId());
        connection.setTimestamp(connectionDTO.getTimestamp());
        return connection;
    }
}
