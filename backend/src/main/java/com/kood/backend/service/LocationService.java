package com.kood.backend.service;

import java.util.Optional;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.kood.backend.dto.LocationDTO;
import com.kood.backend.dto.LocationPoint;
import com.kood.backend.entity.LocationData;
import com.kood.backend.entity.User;
import com.kood.backend.entity.UserLocationData;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.exceptions.NotFoundException;
import com.kood.backend.exceptions.UserLocationDataAlreadyExistsException;
import com.kood.backend.mapper.LocationMapper;
import com.kood.backend.repository.LocationRepository;
import com.kood.backend.repository.UserLocationDataRepository;
import com.kood.backend.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class LocationService {

    private final LocationRepository locationRepository;
    private final UserRepository userRepository;
    private final UserLocationDataRepository userLocationDataRepository;

    public LocationService(LocationRepository locationRepository, UserRepository userRepository,
            UserLocationDataRepository userLocationDataRepository) {
        this.locationRepository = locationRepository;
        this.userRepository = userRepository;
        this.userLocationDataRepository = userLocationDataRepository;
    }

    // Create
    public LocationData createLocation(LocationDTO newLocation) {
        if (newLocation.getPoint() != null) {

            LocationPoint coords = newLocation.getPoint();
            Coordinate coordinate = new Coordinate(coords.getLongitude(), coords.getLatitude());
            Point point = new GeometryFactory().createPoint(coordinate);
            point.setSRID(4326);

            LocationData createdLocation = new LocationData();
            createdLocation.setPoint(point);
            createdLocation.setAccuracy(newLocation.getAccuracy());
            createdLocation.setTimestamp(newLocation.getTimestamp());

            locationRepository.save(createdLocation);
            return createdLocation;
        } else {
            throw new NotFoundException("Location is null or missing, please add a valid <String> in your request");
        }
    }

    public LocationDTO createUserLocation(LocationDTO location, UserDetails userDetails) {
        Optional<LocationData> foundLocation = locationRepository.findExistingLocation(
                location.getPoint().getLongitude(),
                location.getPoint().getLatitude(),
                100);
        Optional<User> foundUser = userRepository.findByEmail(userDetails.getUsername());
        User dataBaseUser = new User();
        if (foundUser.isPresent()) {
            dataBaseUser = foundUser.get();
        }

        if (foundLocation.isPresent()) {
            boolean alreadyBound = userLocationDataRepository.existsByUserAndLocation(dataBaseUser,
                    foundLocation.get());
            if (alreadyBound) {
                throw new UserLocationDataAlreadyExistsException("User: " + dataBaseUser.getUsername()
                        + " is already saved to the location with id: " + foundLocation.get().getId());
            }
            UserLocationData newBinding = new UserLocationData();
            newBinding.setUser(dataBaseUser);
            newBinding.setLocation(foundLocation.get());
            userLocationDataRepository.save(newBinding);
            // bind the new UserLocationData to the actual user as well
            dataBaseUser.setLocation(newBinding);
            userRepository.save(dataBaseUser);
            return LocationMapper.toDTO(foundLocation.get());
        } else {
            LocationData createdLocation = createLocation(location);
            boolean alreadyBound = userLocationDataRepository.existsByUserAndLocation(dataBaseUser, createdLocation);
            if (alreadyBound) {
                throw new UserLocationDataAlreadyExistsException("User: " + dataBaseUser.getUsername()
                        + " is already saved to the location with id: " + foundLocation.get().getId());
            }
            UserLocationData newBinding = new UserLocationData();
            newBinding.setUser(dataBaseUser);
            newBinding.setLocation(createdLocation);
            userLocationDataRepository.save(newBinding);
            // bind the new UserLocationData to the actual user as well
            dataBaseUser.setLocation(newBinding);
            userRepository.save(dataBaseUser);
            return LocationMapper.toDTO(createdLocation);
        }
    }

    public void createMockUserLocation(LocationDTO location, String email) {
        Optional<LocationData> foundLocation = locationRepository.findExistingLocation(
                location.getPoint().getLongitude(),
                location.getPoint().getLatitude(),
                100);
        Optional<User> foundUser = userRepository.findByEmail(email);

        User dataBaseUser = new User();
        if (foundUser.isPresent()) {
            dataBaseUser = foundUser.get();
        }

        if (foundLocation.isPresent()) {
            boolean alreadyBound = userLocationDataRepository.existsByUserAndLocation(dataBaseUser,
                    foundLocation.get());
            if (alreadyBound) {
                throw new UserLocationDataAlreadyExistsException("User: " + dataBaseUser.getUsername()
                        + " is already saved to the location with id: " + foundLocation.get().getId());
            }
            UserLocationData newBinding = new UserLocationData();
            newBinding.setUser(dataBaseUser);
            newBinding.setLocation(foundLocation.get());
            userLocationDataRepository.save(newBinding);
            // bind the new UserLocationData to the actual user as well
            dataBaseUser.setLocation(newBinding);
            userRepository.save(dataBaseUser);
        } else {
            LocationData createdLocation = createLocation(location);
            boolean alreadyBound = userLocationDataRepository.existsByUserAndLocation(dataBaseUser, createdLocation);
            if (alreadyBound) {
                throw new UserLocationDataAlreadyExistsException("User: " + dataBaseUser.getUsername()
                        + " is already saved to the location with id: " + foundLocation.get().getId());
            }
            UserLocationData newBinding = new UserLocationData();
            newBinding.setUser(dataBaseUser);
            newBinding.setLocation(createdLocation);
            userLocationDataRepository.save(newBinding);
            // bind the new UserLocationData to the actual user as well
            dataBaseUser.setLocation(newBinding);
            userRepository.save(dataBaseUser);
        }
    }

    // Retrieve
    public LocationDTO getLocationById(Long id) {
        Optional<LocationData> existingLocation = locationRepository.findById(id);
        if (existingLocation.isPresent()) {
            LocationDTO foundLocationDTO = LocationMapper.toDTO(existingLocation.get());
            return foundLocationDTO;
        }
        throw new BadRequestException("Location with the id: " + id + "not found.");
    }

    public UserLocationData getUserLocationDataById(Long id) {
        Optional<UserLocationData> existingLocation = userLocationDataRepository
                .findByUser(userRepository.getById(id));
        if (existingLocation.isPresent()) {
            UserLocationData foundLocation = existingLocation.get();
            return foundLocation;
        }
        throw new BadRequestException("UserLocationData with the id: " + id + "not found.");
    }

    // public Set<Location> getAllLocationsOfUse() {
    // }

    // Update

    @Transactional
    public LocationDTO updateLocation(LocationDTO incomingLocation) {
        if (incomingLocation.getId() != null) {
            Optional<LocationData> existingLocation = locationRepository.findById(incomingLocation.getId());
            if (existingLocation.isPresent()) {
                LocationData updatedLocation = existingLocation.get();

                LocationPoint coords = incomingLocation.getPoint();
                Coordinate coordinate = new Coordinate(coords.getLongitude(), coords.getLatitude());
                Point point = new GeometryFactory().createPoint(coordinate);
                point.setSRID(4326);
                updatedLocation.setPoint(point);

                locationRepository.save(updatedLocation);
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
        if (locationRepository.existsById(id)) {
            locationRepository.deleteById(id);
        } else {
            throw new NotFoundException("No Location found with the id: " + id);
        }
    }

    // public convertToJSONObject(){

    // }

}
