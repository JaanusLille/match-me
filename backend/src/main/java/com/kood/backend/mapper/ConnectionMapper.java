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




// package com.kood.backend.mapper;

// import com.kood.backend.dto.ConnectionDTO;
// import com.kood.backend.entity.Connection;

// public class ConnectionMapper {
//     public static ConnectionDTO toDTO(Connection connection) {
//         if (connection == null) {
//             return null;
//         }
//         return ConnectionDTO.builder()
//                 .id(connection.getId())
//                 .createdAt(connection.getCreatedAt())
//                 .build();
//     }

//     public static Connection toEntity(ConnectionDTO connectionDTO) {
//         if (connectionDTO == null) {
//             return null;
//         }
//         Connection connection = new Connection();
//         connection.setId(connectionDTO.getId());
//         connection.setCreatedAt(connectionDTO.getCreatedAt());
//         return connection;
//     }
// }
