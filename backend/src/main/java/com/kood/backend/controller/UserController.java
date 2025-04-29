// package main.java.com.jaanus.backend.controller;
package com.kood.backend.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.kood.backend.dto.RegisterRequest;
import com.kood.backend.exceptions.EmailAlreadyExistsException;
import com.kood.backend.exceptions.UsernameAlreadyExistsException;
import com.kood.backend.exceptions.UsernameAndEmailAlreadyExistException;
import com.kood.backend.service.UserService;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000") // Allow frontend dev server
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // -----------------------------------------------------------------------------------
    // THIS ENDPOINT IS HERE, BECAUSE IT RETURNS THE USER REGISTRATION DATA TO
    // POSTMAN
    // YOU MAY USE IT FOR TESTING:
    //
    // @PostMapping("/register")
    // public User register(@RequestBody RegisterRequest request) {
    // return userService.registerUser(request.getEmail(), request.getUsername(),
    // request.getPassword());
    // }
    // -----------------------------------------------------------------------------------

    // -----------------------------------------------------------------------------------
    // LATER THIS ENDPOINT WILL ALSO INCLUDE THE JWT:
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        System.err.println(request);
        try {
            userService.registerUser(request.getEmail(), request.getUsername(), request.getPassword());
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Registration successful"));
        } catch (UsernameAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (EmailAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (UsernameAndEmailAlreadyExistException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            // Log the unexpected error
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Registration failed due to an unexpected error"));
        }
    }
}
