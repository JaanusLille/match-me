package com.kood.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class InterestDTO {
    private Long id;
    @NotBlank
    private String interest;

}
