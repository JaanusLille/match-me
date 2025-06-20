package com.kood.backend.mapper;

import com.kood.backend.dto.ChatDTOs.ConnectionDTO;
import com.kood.backend.entity.Connection;

public class ConnectionMapper {

    public static ConnectionDTO toDTO(Connection connection, String lastMessagePreview, Long unreadCount) {
        return ConnectionDTO.builder()
                .id(connection.getId())
                .sender(connection.getSender())
                .receiver(connection.getReceiver())
                .lastMessagePreview(lastMessagePreview)
                .lastMessageTimestamp(connection.getLastMessageTimestamp())
                .unreadCount(unreadCount)
                .build();
    }

}
