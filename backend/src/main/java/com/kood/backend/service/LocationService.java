package com.kood.backend.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.Location;
import com.kood.backend.repository.LocationRepository;

@Service
public class LocationService {

    private final LocationRepository LocationRepository;

    public LocationService(LocationRepository LocationRepository) {
        this.LocationRepository = LocationRepository;
    }

    public void saveLocationEntity(UserDTO userData) {
        Optional<Location> existingLocation = LocationRepository.findById(userData.getId()); //
        Location updatedLocation = existingLocation.get();
        LocationRepository.save(updatedLocation);
    }

}
