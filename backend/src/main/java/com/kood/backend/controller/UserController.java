package com.kood.backend.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.kood.backend.dto.LocationDTO;
import com.kood.backend.dto.UserDTO;
import com.kood.backend.dto.UserLocationDTO;
import com.kood.backend.entity.User;
import com.kood.backend.mapper.LocationMapper;
import com.kood.backend.mapper.UserMapper;
import com.kood.backend.security.UserDetailsImpl;
import com.kood.backend.service.LocationService;
import com.kood.backend.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

        private final LocationService locationService;
        private final UserService userService;

        @Autowired
        private UserMapper userMapper;

        public UserController(UserService userService, LocationService locationService) {
                this.userService = userService;
                this.locationService = locationService;
        }

        @PostMapping("/createLocation")
        public ResponseEntity<Map<String, Object>> createLocation(@AuthenticationPrincipal UserDetailsImpl userDetails,
                        @RequestBody LocationDTO location) {
                LocationDTO createdLocation = LocationMapper.toDTO(locationService.createLocation(location));
                Map<String, Object> response = new HashMap<>();
                response.put("location", createdLocation);
                response.put("message", "Location successfully created with ID : " + createdLocation.getId());
                return ResponseEntity.status(HttpStatus.OK)
                                .body(response);
        }

        @PostMapping("/createUserLocation")
        public ResponseEntity<Map<String, Object>> createUserLocation(
                        @AuthenticationPrincipal UserDetailsImpl userDetails,
                        @RequestBody LocationDTO location) {
                UserLocationDTO retrievedLocation = locationService.createUserLocation(location,
                                userDetails);
                Map<String, Object> response = new HashMap<>();
                response.put("userLocation", retrievedLocation);
                response.put("message", "UserLocation successfully created for user ID: " + userDetails.getId());
                return ResponseEntity.status(HttpStatus.OK)
                                .body(response);
        }

        @GetMapping("/getLocation/{id}")
        public ResponseEntity<Map<String, Object>> getMethodName(@AuthenticationPrincipal UserDetailsImpl userDetails,
                        @PathVariable Long id) {
                LocationDTO retrievedLocation = locationService.getLocationById(id);
                Map<String, Object> response = new HashMap<>();
                response.put("location", retrievedLocation);
                response.put("message", "Successfully retrieved <location> with ID: " + id);
                return ResponseEntity.status(HttpStatus.OK)
                                .body(response);
        }

        @GetMapping("/{id}")
        public ResponseEntity<Map<String, Object>> getUserById(
                        @AuthenticationPrincipal UserDetailsImpl userDetails,
                        @PathVariable Long id) {
                User retrievedUser = userService.getUserById(id);
                Map<String, Object> response = new HashMap<>();
                if (retrievedUser == null) {
                        response.put("message", "User with the ID: " + userDetails.getId() + " not found");
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }
                response.put("profile", retrievedUser);
                response.put("message", "Successfully retrieved <user> with ID: " + userDetails.getId());
                return ResponseEntity.status(HttpStatus.OK)
                                .body(response);
        }

        @GetMapping("/{id}/bio")
        public ResponseEntity<Map<String, Object>> getUserBioById(
                        @AuthenticationPrincipal UserDetailsImpl userDetails,
                        @PathVariable Long id) {
                User retrievedUser = userService.getUserById(id);
                Map<String, Object> response = new HashMap<>();
                if (retrievedUser == null) {
                        response.put("message", "User with the ID: " + userDetails.getId() + " not found");
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }
                response.put("profile", retrievedUser);
                response.put("message", "Successfully retrieved bio for <user> with ID: " + userDetails.getId());
                return ResponseEntity.status(HttpStatus.OK)
                                .body(response);
        }

        @GetMapping("/{id}/profile")
        public ResponseEntity<Map<String, Object>> getUserProfileById(
                        @AuthenticationPrincipal UserDetailsImpl userDetails,
                        @PathVariable Long id) {
                UserDTO retrievedUser = userMapper.toCompleteDTO(userService.getUserById(id));
                Map<String, Object> response = new HashMap<>();
                if (retrievedUser == null) {
                        response.put("message", "User with the ID: " + userDetails.getId() + " not found");
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }
                response.put("profile", retrievedUser);
                response.put("message", "Successfully retrieved profile for <user> with ID: " + userDetails.getId());
                return ResponseEntity.status(HttpStatus.OK)
                                .body(response);
        }

        @GetMapping("/me")
        public ResponseEntity<Map<String, Object>> getMe(
                        @AuthenticationPrincipal UserDetailsImpl userDetails) {
                UserDTO retrievedUser = userMapper.toDTO(userService.getUserById(userDetails.getId()));
                Map<String, Object> response = new HashMap<>();
                if (retrievedUser == null) {
                        response.put("message", "User with the ID: " + userDetails.getId() + " not found");
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }
                response.put("bio", retrievedUser);
                response.put("message", "Successfully retrieved <me>");
                return ResponseEntity.status(HttpStatus.OK)
                                .body(response);
        }

        @GetMapping("/me/bio")
        public ResponseEntity<Map<String, Object>> getMeBio(
                        @AuthenticationPrincipal UserDetailsImpl userDetails) {
                UserDTO retrievedUser = userMapper.toCompleteDTO(userService.getUserById(userDetails.getId()));
                Map<String, Object> response = new HashMap<>();
                if (retrievedUser == null) {
                        response.put("message", "<me> with the ID: " + userDetails.getId() + " not found");
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }
                response.put("bio", retrievedUser);
                response.put("message", "Successfully retrieved <me> bio");
                return ResponseEntity.status(HttpStatus.OK)
                                .body(response);
        }

        @GetMapping("/me/profile")
        public ResponseEntity<Map<String, Object>> getMeProfile(
                        @AuthenticationPrincipal UserDetailsImpl userDetails) {
                UserDTO retrievedUser = userMapper.toCompleteDTO(userService.getUserById(userDetails.getId()));
                Map<String, Object> response = new HashMap<>();

                if (retrievedUser == null) {
                        response.put("message", "<me> with the ID: " + userDetails.getId() + " not found");
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }
                response.put("profile", retrievedUser);
                response.put("message", "Successfully retrieved <me> profile");
                return ResponseEntity.status(HttpStatus.OK)
                                .body(response);
        }

        @PutMapping("/me/profile/location")
        public ResponseEntity<Map<String, Object>> updateMeProfileLocation(
                        @AuthenticationPrincipal UserDetailsImpl userDetails, @RequestBody LocationDTO locationData) {

                LocationDTO createdLocation = LocationMapper.toDTO(locationService.createLocation(locationData));
                UserLocationDTO newBinding = locationService.createUserLocation(createdLocation, userDetails);

                Map<String, Object> response = new HashMap<>();
                if (createdLocation == null) {
                        response.put("message", "Location creation failed");
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }
                response.put("locationId", newBinding.getLocationId());
                response.put("message", "Successfully updated <me> profile location");
                return ResponseEntity.status(HttpStatus.OK)
                                .body(response);
        }

        @PatchMapping("/me/profile")
        public ResponseEntity<Map<String, Object>> updateProfile(@AuthenticationPrincipal UserDetailsImpl userDetails,
                        @RequestBody UserDTO userData) {
                UserDTO updatedUser = userService.updateProfile(userDetails, userData);
                Map<String, Object> response = new HashMap<>();
                response.put("me/profile", updatedUser);
                response.put("message", "Successfully updated user data");
                System.err.println("User data patch successfully completed");
                return ResponseEntity.status(HttpStatus.OK)
                                .body(response);
        }
}
