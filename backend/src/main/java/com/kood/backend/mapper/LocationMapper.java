package com.kood.backend.mapper;

import com.kood.backend.dto.LocationDTO;
import com.kood.backend.entity.Location;

public interface LocationMapper {
    // static because there will be only one of these methods
    public static LocationDTO toDTO(Location location) {
        if (location == null) {
            return null;
        }
        return LocationDTO.builder()
                .id(location.getId())
                .location(location.getLocation())
                .build();
    }

    public static Location toEntity(LocationDTO locationDTO) {
        if (locationDTO == null) {
            return null;
        }
        Location location = new Location();
        location.setId(locationDTO.getId());
        location.setLocation(locationDTO.getLocation());
        return location;
    }
}
