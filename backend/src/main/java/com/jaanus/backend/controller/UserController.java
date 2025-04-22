package com.jaanus.backend.controller;

import com.jaanus.backend.dto.LoginRequest;
import com.jaanus.backend.service.UserService;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173") // Allow frontend dev server
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // -----------------------------------------------------------------------------------
    // USER-REGISTER ENDPOINT 1
    // THIS ENDPOINT IS HERE, BECAUSE IT RETURNS THE USER REGISTRATION DATA TO
    // POSTMAN
    // YOU MAY USE IT FOR TESTING

    // @PostMapping("/register")
    // public User register(@RequestBody RegisterRequest request) {
    // return userService.registerUser(request.getEmail(), request.getUsername(),
    // request.getPassword());
    // }

    // -----------------------------------------------------------------------------------

    // -----------------------------------------------------------------------------------
    // USER-REGISTER ENDPOINT 2

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        String jwt = userService.registerUser(request.getEmail(), request.getUsername(), request.getPassword());
        return ResponseEntity.ok(Map.of("token", jwt));
    }

    // -----------------------------------------------------------------------------------
    // USER-LOGIN ENDPOINT

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        String jwt = userService.loginUser(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(Map.of("token", jwt));
    }

    // -----------------------------------------------------------------------------------
    // -----------------------------------------------------------------------------------

    // DTO class for the request payload
    public static class RegisterRequest {
        private String email;
        private String username;
        private String password;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
