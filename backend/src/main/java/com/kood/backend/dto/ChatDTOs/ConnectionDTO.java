package com.kood.backend.dto.ChatDTOs;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConnectionDTO {

    private Long id;

    private Long sender;

    private Long receiver;

    private String lastMessagePreview;

    private Instant createdAt;

    private Instant lastMessageTimestamp;

    private Long unreadCount;

    private String status;
}
