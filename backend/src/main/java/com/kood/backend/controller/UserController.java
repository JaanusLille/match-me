package com.kood.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.service.UserService;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "http://localhost:3000") // Allow frontend dev server
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Moved login and registration to a separate controller with it's own service,
    // so that UserController would only be responsible for user data and its
    // business logic, all authentication will go under Auth (JWT and security)
    // This endpoint will return the authenticated user's details (for testing the
    // JWT token)
    @PutMapping("/updateUserTEST")
    public ResponseEntity<Object> updateUserDetails(
            @AuthenticationPrincipal UserDetails userDetails, // This is just to access the user data that got
                                                              // authenticated, the security check happens before it
                                                              // even reaches the controller, so this could be used to
                                                              // compare details and perform additional checks to verify
                                                              // nothing suspicious is going on
            @RequestBody UserDTO userData) {
        userService.updateUserDetails(userDetails, userData);
        return ResponseEntity.status(HttpStatus.OK).body("Successfully updated user data");
    }

    @PutMapping("/updateEntityTEST")
    public ResponseEntity<Object> updateEntityDetails(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UserDTO userData) {
        userService.updateUserDetails(userDetails, userData);
        return ResponseEntity.status(HttpStatus.OK).body("Successfully updated entity data");
    }

    @GetMapping("/me")
    public ResponseEntity<Object> getUserDetails(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.OK).body("Authenticated user: " + userDetails.getUsername());
    }
}
