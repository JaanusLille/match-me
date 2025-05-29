package com.kood.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class PurposeOfUseDTO {
    private Long id;

    private String name;

}
