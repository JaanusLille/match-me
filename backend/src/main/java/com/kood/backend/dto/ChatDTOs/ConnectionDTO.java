package com.kood.backend.dto.ChatDTOs;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConnectionDTO {

    private Long id;

    private Long sender;

    private Long receiver;

    private String lastMessagePreview;

    private LocalDateTime createdAt;

    private LocalDateTime lastMessageTimestamp;

    private Long unreadCount;

    private String status;
}
