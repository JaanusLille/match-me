package com.kood.backend.controller;

import org.springframework.web.bind.annotation.*;

import com.kood.backend.service.PurposeOfUseService;
import com.kood.backend.service.UserService;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "http://localhost:3000") // Allow frontend dev server
public class UserController {

    private final UserService userService;
    private final PurposeOfUseService purposeOfUseService;

    public UserController(UserService userService, PurposeOfUseService purposeOfUseService) {
        this.userService = userService;
        this.purposeOfUseService = purposeOfUseService;
    }

    // Moved login and registration to a separate controller with it's own service,
    // so that UserController would only be responsible for user data and its
    // business logic, all authentication will go under Auth (JWT and security)
    // This endpoint will return the authenticated user's details (for testing the
    // JWT token)

}
