package com.kood.backend.dto.ChatDTOs;

import lombok.Data;

@Data
public class SendMessageDTO {
    private Long sender;
    private Long receiver;
    private String content;
}