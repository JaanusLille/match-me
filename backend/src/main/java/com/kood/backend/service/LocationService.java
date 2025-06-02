package com.kood.backend.service;

import java.time.LocalTime;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kood.backend.dto.LocationDTO;
import com.kood.backend.entity.Location;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.exceptions.NotFoundException;
import com.kood.backend.mapper.LocationMapper;
import com.kood.backend.repository.LocationRepository;

import jakarta.transaction.Transactional;

@Service
public class LocationService {

    private final LocationRepository LocationRepository;

    public LocationService(LocationRepository LocationRepository) {
        this.LocationRepository = LocationRepository;
    }

    // Create
    public void createLocation(LocationDTO newLocation) {
        if (newLocation.getLocation() != null) {
            Location createdLocation = new Location();
            createdLocation.setLocation(newLocation.getLocation());
            createdLocation.setCreatedAt(LocalTime.now().toString());
            LocationRepository.save(createdLocation);
        } else {
            throw new NotFoundException("Location is null or missing, please add a valid <String> in your request");
        }
    }

    // Retrieve
    public LocationDTO getLocationById(Long id) {
        Optional<Location> existingLocation = LocationRepository.findById(id);
        if (existingLocation.isPresent()) {
            LocationDTO foundLocationDTO = LocationMapper.toDTO(existingLocation.get());
            return foundLocationDTO;
        }
        throw new BadRequestException("Location with the id: " + id + "not found.");
    }

    // public Set<Location> getAllLocationsOfUse() {
    // }

    // Update

    @Transactional
    public LocationDTO updateLocation(LocationDTO incomingLocation) {
        if (incomingLocation.getId() != null) {
            Optional<Location> existingLocation = LocationRepository.findById(incomingLocation.getId());
            if (existingLocation.isPresent()) {
                Location updatedLocation = existingLocation.get();
                updatedLocation.setLocation(incomingLocation.getLocation());
                LocationRepository.save(updatedLocation);
                return LocationMapper.toDTO(updatedLocation);
            } else {
                createLocation(incomingLocation);
                return incomingLocation;
            }
        } else {
            createLocation(incomingLocation);
            return incomingLocation;
        }
    }

    // Delete
    public void deleteLocationById(Long id) {
        if (LocationRepository.existsById(id)) {
            LocationRepository.deleteById(id);
        } else {
            throw new NotFoundException("No Location found with the id: " + id);
        }
    }

}
