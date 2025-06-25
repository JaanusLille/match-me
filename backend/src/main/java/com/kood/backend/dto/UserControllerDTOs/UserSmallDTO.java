package com.kood.backend.dto.UserControllerDTOs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class UserSmallDTO {
    // Builder for other DTOs that might have more fields for ease of use?
    // Seems neat to use
    // Putting here only the fields that the user themselves can update
    private Long id;

    private String username;

    private String profileImageName;

}