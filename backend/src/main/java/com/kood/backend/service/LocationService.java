package com.kood.backend.service;

import java.util.Optional;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;

import com.kood.backend.dto.UserLocationDTO;
import com.kood.backend.dto.UserLocationPoint;
import com.kood.backend.entity.UserLocationData;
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
    public void createLocation(UserLocationDTO newLocation) {
        if (newLocation.getPoint() != null) {

            UserLocationPoint coords = newLocation.getPoint();
            Coordinate coordinate = new Coordinate(coords.getLatitude(), coords.getLongitude());
            Point point = new GeometryFactory().createPoint(coordinate);
            point.setSRID(4326);

            UserLocationData createdLocation = new UserLocationData();
            createdLocation.setPoint(point);
            createdLocation.setAccuracy(newLocation.getAccuracy());

            LocationRepository.save(createdLocation);
        } else {
            throw new NotFoundException("Location is null or missing, please add a valid <String> in your request");
        }
    }

    // Retrieve
    public UserLocationDTO getLocationById(Long id) {
        Optional<UserLocationData> existingLocation = LocationRepository.findById(id);
        if (existingLocation.isPresent()) {
            UserLocationDTO foundLocationDTO = LocationMapper.toDTO(existingLocation.get());
            return foundLocationDTO;
        }
        throw new BadRequestException("Location with the id: " + id + "not found.");
    }

    // public Set<Location> getAllLocationsOfUse() {
    // }

    // Update

    @Transactional
    public UserLocationDTO updateLocation(UserLocationDTO incomingLocation) {
        if (incomingLocation.getId() != null) {
            Optional<UserLocationData> existingLocation = LocationRepository.findById(incomingLocation.getId());
            if (existingLocation.isPresent()) {
                UserLocationData updatedLocation = existingLocation.get();

                UserLocationPoint coords = incomingLocation.getPoint();
                Coordinate coordinate = new Coordinate(coords.getLatitude(), coords.getLongitude());
                Point point = new GeometryFactory().createPoint(coordinate);
                point.setSRID(4326);
                updatedLocation.setPoint(point);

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

    // public convertToJSONObject(){

    // }

    // {
    // "coords": {
    // "latitude": 48.432044,
    // "longitude": -71.060316,
    // "altitude": null,
    // "accuracy": 15,
    // "altitudeAccuracy": null,
    // "heading": null,
    // "speed": null
    // },
    // "timestamp": 1717506000000
    // }
}
