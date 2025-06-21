package com.kood.backend.dto.LocationDTOs;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class NamedLocationDTO {
    private Long id;
    private String name;
    private LocationPoint point;
    private double accuracy;
    private LocalDateTime timestamp;
}
