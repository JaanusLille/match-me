package com.kood.backend.mapper;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.kood.backend.dto.LocationDTO;
import com.kood.backend.dto.UserLocationDTO;
import com.kood.backend.entity.Location;
import com.kood.backend.entity.User;
import com.kood.backend.entity.UserLocation;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.repository.LocationRepository;
import com.kood.backend.repository.UserRepository;
import com.kood.backend.service.UserService;

@Component
public class UserLocationMapperImpl implements UserLocationMapper {

    private final LocationRepository locationRepository;
    private final UserRepository userRepository;

    public UserLocationMapperImpl(LocationRepository locationRepository, UserRepository userRepository) {
        this.locationRepository = locationRepository;
        this.userRepository = userRepository;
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
        Optional<User> existingUser = userRepository.findById(locationDTO.getUserId());
        if (existingUser.isPresent()) {
            userLocation.setUser(existingUser.get());
        } else {
            throw new BadRequestException(
                    "User with the id: " + locationDTO.getId() + "not found during entity conversion.");
        }

        Optional<Location> existingLocation = locationRepository.findById(locationDTO.getLocationId());
        if (existingLocation.isPresent()) {
            userLocation.setLocation(existingLocation.get());
        } else {
            throw new BadRequestException(
                    "Location with the id: " + locationDTO.getLocationId() + "not found during entity conversion.");
        }
        return userLocation;
    }
}
