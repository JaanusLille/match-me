package com.kood.backend.mapper;

import com.kood.backend.dto.UserLocationDTO;
import com.kood.backend.entity.UserLocation;

public interface UserLocationMapper {
    UserLocation toEntity(UserLocationDTO UserLocationDTO);

    UserLocationDTO toDTO(UserLocation user);
}
