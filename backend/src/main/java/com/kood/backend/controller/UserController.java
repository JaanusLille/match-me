package com.kood.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.kood.backend.dto.LocationDTO;
import com.kood.backend.dto.UserDTO;
import com.kood.backend.mapper.LocationMapper;
import com.kood.backend.mapper.UserMapper;
import com.kood.backend.service.LocationService;
import com.kood.backend.service.UserService;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000") // Allow frontend dev server
public class UserController {

        private final LocationService locationService;
        private final UserService userService;

        public UserController(UserService userService, LocationService locationService) {
                this.userService = userService;
                this.locationService = locationService;

        }

        @PostMapping("/createLocation")
        public ResponseEntity<Object> createLocation(@AuthenticationPrincipal UserDetails userDetails,
                        @RequestBody LocationDTO location) {
                LocationDTO createdLocation = LocationMapper.toDTO(locationService.createLocation(location));
                return ResponseEntity.status(HttpStatus.OK)
                                .body("Created userLocation for user:  " + userDetails.getUsername()
                                                + "  with the location: " + createdLocation);
        }

        @PostMapping("/createUserLocationData")
        public ResponseEntity<Object> createUserLocationData(@AuthenticationPrincipal UserDetails userDetails,
                        @RequestBody LocationDTO location) {
                LocationDTO retrievedLocation = locationService.createUserLocation(location, userDetails);
                return ResponseEntity.status(HttpStatus.OK)
                                .body("Created userLocation for user:  " + userDetails.getUsername()
                                                + "  with the location: " + retrievedLocation
                                                + "  and created UserLocationData between them");
        }

        @GetMapping("/getLocation/{id}")
        public ResponseEntity<Object> getMethodName(@AuthenticationPrincipal UserDetails userDetails,
                        @PathVariable Long id) {
                LocationDTO foundLocation = locationService.getLocationById(id);
                return ResponseEntity.status(HttpStatus.OK)
                                .body("Retrieved location with id " + id + "  and it contains:  " + foundLocation);
        }

        @GetMapping("/{id}")
        public ResponseEntity<Object> getUserById(
                        @AuthenticationPrincipal UserDetails userDetails,
                        @PathVariable Long id) {
                UserDTO retrievedUser = userService.getUserById(id);
                return ResponseEntity.status(HttpStatus.OK)
                                .body("Retrieved user from database with id: " + retrievedUser.getId()
                                                + " and username: ' "
                                                + retrievedUser.getUsername() + " '");
        }

        @GetMapping("/{id}/bio")
        public ResponseEntity<Object> getUserBioById(
                        @AuthenticationPrincipal UserDetails userDetails,
                        @PathVariable Long id) {
                UserDTO retrievedUser = userService.getUserById(id);
                return ResponseEntity.status(HttpStatus.OK)
                                .body("Retrieved user bio from database with id: " + retrievedUser.getId()
                                                + " and username: ' "
                                                + retrievedUser.getUsername() + " '");
        }

        @GetMapping("/{id}/profile")
        public ResponseEntity<Object> getUserProfileById(
                        @AuthenticationPrincipal UserDetails userDetails,
                        @PathVariable Long id) {
                UserDTO retrievedUser = userService.getUserById(id);
                return ResponseEntity.status(HttpStatus.OK)
                                .body("Retrieved user profile from database with id: " + retrievedUser.getId()
                                                + " and username: ' "
                                                + retrievedUser.getUsername() + " '");
        }

        @GetMapping("/me/")
        public ResponseEntity<Object> getMeById(
                        @AuthenticationPrincipal UserDetails userDetails) {
                UserDTO retrievedUser = UserMapper.toDTO(userService.getUserByEmail(userDetails));
                return ResponseEntity.status(HttpStatus.OK)
                                .body("Retrieved user(me) from database with id: " + retrievedUser.getId()
                                                + " and username: ' "
                                                + retrievedUser.getUsername() + " '");
        }

        @GetMapping("/me/bio")
        public ResponseEntity<Object> getMeBioById(
                        @AuthenticationPrincipal UserDetails userDetails) {
                UserDTO retrievedUser = UserMapper.toDTO(userService.getUserByEmail(userDetails)); // Whatever happens
                                                                                                   // here can
                                                                                                   // be changed later,
                                                                                                   // a
                                                                                                   // separte method in
                                                                                                   // the
                                                                                                   // service for it and
                                                                                                   // such
                return ResponseEntity.status(HttpStatus.OK)
                                .body("Retrieved user(me) bio from database with id: " + retrievedUser.getId()
                                                + " and username: ' "
                                                + retrievedUser.getUsername() + " '");
        }

        @GetMapping("/me/profile")
        public ResponseEntity<Object> getMeProfileById(
                        @AuthenticationPrincipal UserDetails userDetails) {
                UserDTO retrievedUser = UserMapper.toDTO(userService.getUserByEmail(userDetails));
                return ResponseEntity.status(HttpStatus.OK)
                                .body("Retrieved user(me) profile from database with id: " + retrievedUser.getId()
                                                + " and username: ' "
                                                + retrievedUser.getUsername() + " '");
        }

        @PatchMapping("/me/profile")
        public ResponseEntity<Object> updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                        UserDTO userData) {
                UserDTO updatedUser = userService.updateProfile(userDetails, userData);
                return ResponseEntity.status(HttpStatus.OK)
                                .body("Updated user(me) profile by token with id: " + updatedUser.getId()
                                                + " and name: " + updatedUser.getUsername());
        }

        // Moved login and registration to a separate controller with it's own service,
        // so that UserController would only be responsible for user data and its
        // business logic, all authentication will go under Auth (JWT and security)
        // This endpoint will return the authenticated user's details (for testing the
        // JWT token)

}
