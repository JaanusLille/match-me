package com.kood.backend.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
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
@CrossOrigin(origins = "http://localhost:5173") // Allow frontend dev server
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
        public ResponseEntity<?> getUserById(
                        @AuthenticationPrincipal UserDetails userDetails,
                        @PathVariable Long id) {
                UserDTO retrievedUser = userService.getUserById(id);
                if (retrievedUser == null) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
                }
                return ResponseEntity.status(HttpStatus.OK)
                                .body(retrievedUser);
        }

        @GetMapping("/{id}/bio")
        public ResponseEntity<?> getUserBioById(
                        @AuthenticationPrincipal UserDetails userDetails,
                        @PathVariable Long id) {
                UserDTO retrievedUser = userService.getUserById(id);
                if (retrievedUser == null) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
                }
                return ResponseEntity.status(HttpStatus.OK)
                                .body(retrievedUser);
        }

        @GetMapping("/{id}/profile")
        public ResponseEntity<?> getUserProfileById(
                        @AuthenticationPrincipal UserDetails userDetails,
                        @PathVariable Long id) {
                UserDTO retrievedUser = userService.getUserById(id);
                if (retrievedUser == null) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
                }
                return ResponseEntity.status(HttpStatus.OK)
                                .body(retrievedUser);
        }

        @GetMapping("/me/")
        public ResponseEntity<?> getMe(
                        @AuthenticationPrincipal UserDetails userDetails) {
                UserDTO retrievedUser = userMapper.toDTO(userService.getUserByEmail(userDetails));
                if (retrievedUser == null) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
                }
                return ResponseEntity.status(HttpStatus.OK)
                                .body(retrievedUser);
        }

        @GetMapping("/me/bio")
        public ResponseEntity<?> getMeBio(
                        @AuthenticationPrincipal UserDetails userDetails) {
                UserDTO retrievedUser = userMapper.toCompleteDTO(userService.getUserByEmail(userDetails));
                if (retrievedUser == null) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
                }
                return ResponseEntity.status(HttpStatus.OK)
                                .body(retrievedUser);
        }

        @GetMapping("/me/profile")
        public ResponseEntity<?> getMeProfile(
                        @AuthenticationPrincipal UserDetails userDetails) {
                UserDTO retrievedUser = userMapper.toCompleteDTO(userService.getUserByEmail(userDetails));
                if (retrievedUser == null) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
                }
                return ResponseEntity.status(HttpStatus.OK)
                                .body(retrievedUser);
        }

        @PatchMapping("/me/profile")
        public ResponseEntity<UserDTO> updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                        UserDTO userData) {
                UserDTO updatedUser = userService.updateProfile(userDetails, userData);
                return ResponseEntity.status(HttpStatus.OK)
                                .body(updatedUser);
        }

}
