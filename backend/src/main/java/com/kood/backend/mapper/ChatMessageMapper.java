package com.kood.backend.mapper;

import com.kood.backend.dto.ChatDTOs.ChatMessageDTO;
import com.kood.backend.entity.ChatMessage;

import java.time.format.DateTimeFormatter;

public class ChatMessageMapper {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public static ChatMessageDTO toDTO(ChatMessage message) {
        return ChatMessageDTO.builder()
                .id(message.getId())
                .connectionId(message.getConnection().getId())
                .sender(message.getSender())
                .receiver(message.getReceiver())
                .content(message.getContent())
                .status(message.getStatus().name())
                .timestamp(message.getTimestamp().format(FORMATTER))
                .build();
    }

    public static ChatMessage fromDTO(ChatMessageDTO dto) {
        ChatMessage message = new ChatMessage();
        message.setId(dto.getId());
        message.setSender(dto.getSender());
        message.setReceiver(dto.getReceiver());
        message.setContent(dto.getContent());
        // Connection must be injected manually based on dto.getConnectionId()
        return message;
    }
}







// package com.kood.backend.mapper;

// import com.kood.backend.dto.ChatMessageDTO;
// import com.kood.backend.entity.ChatMessage;
// import com.kood.backend.service.HelperMethods.DateUtilities;

// public class ChatMessageMapper {

//     public static ChatMessageDTO toDTO(ChatMessage chatMessage) {
//         if (chatMessage == null) {
//             return null;
//         }
//         return ChatMessageDTO.builder()
//                 .id(chatMessage.getId())
//                 .sender(chatMessage.getSender())
//                 .receiver(chatMessage.getReceiver())
//                 .content(chatMessage.getContent())
//                 .build();
//     }

//     public static ChatMessage toEntity(ChatMessageDTO chatMessageDTO) { //////////////////// This needs to be changed to
//                                                                         //////////////////// something completely
//                                                                         //////////////////// different I assume, doesn't
//                                                                         //////////////////// seem right
//         if (chatMessageDTO == null) {
//             return null;
//         }
//         ChatMessage chatMessage = new ChatMessage();
//         chatMessage.setId(chatMessageDTO.getId());
//         chatMessage.setTimestamp(DateUtilities.convertToLocalDateTime(chatMessageDTO.getTimestamp()));
//         chatMessage.setSender(chatMessageDTO.getSender());
//         chatMessage.setReceiver(chatMessage.getReceiver());
//         chatMessage.setContent(chatMessageDTO.getContent());
//         return chatMessage;
//     }
// }

