package com.kood.backend.mapper;

import com.kood.backend.dto.UserLocationDTO;
import com.kood.backend.entity.UserLocation;
import com.kood.backend.service.LocationService;
import com.kood.backend.service.UserService;

public class UserLocationMapperImpl implements UserLocationMapper {

    private final UserService userService;
    private final LocationService locationService;

    public UserLocationMapperImpl(UserService userService, LocationService locationService) {
        this.userService = userService;
        this.locationService = locationService;
    }

    public UserLocationDTO toDTO(UserLocation location) {
        if (location == null) {
            return null;
        }
        return UserLocationDTO.builder()
                .id(location.getId())
                .locationId(location.getId())
                .userId(location.getUser().getId())
                .build();
    }

    public UserLocation toEntity(UserLocationDTO locationDTO) {
        if (locationDTO == null) {
            return null;
        }
        UserLocation userLocation = new UserLocation();
        userLocation.setId(locationDTO.getId());
        userLocation.setUser(userService.getUserById(locationDTO.getUserId()));
        userLocation.setLocation(LocationMapper.toEntity(locationService.getLocationById(locationDTO.getLocationId())));
        return userLocation;
    }
}
