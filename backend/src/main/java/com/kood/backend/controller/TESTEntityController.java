package com.kood.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kood.backend.dto.PurposeOfUseDTO;
import com.kood.backend.dto.UserDTO;
import com.kood.backend.service.PurposeOfUseService;
import com.kood.backend.service.UserService;

//////////////////////////////////////// THIS IS FOR TESTING ONLY, REMOVE WHEN BACKEND IS FUNCTIONAL
@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "http://localhost:3000") // Allow frontend dev server
public class TestEntityController {

    private final UserService userService;
    private final PurposeOfUseService purposeOfUseService;

    public TestEntityController(UserService userService, PurposeOfUseService purposeOfUseService) {
        this.userService = userService;
        this.purposeOfUseService = purposeOfUseService;
    }

    @PutMapping("/updateUser")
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

    @PostMapping("/createEntity")
    public ResponseEntity<Object> createEntityDetails(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody PurposeOfUseDTO userData) {
        purposeOfUseService.createPurposeOfUse(userData);
        return ResponseEntity.status(HttpStatus.OK).body("Successfully created entity data");
    }

    @GetMapping("/getEntity/{id}")
    public ResponseEntity<Object> getEntityById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        PurposeOfUseDTO receivedDTO = purposeOfUseService.getPurposeOfUseById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body("Retrieved from database with id: " + receivedDTO.getId() + " and purpose: "
                        + receivedDTO.getPurpose());
    }

    @PutMapping("/updateEntity")
    public ResponseEntity<Object> updateEntityDetails(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody PurposeOfUseDTO userData) {
        PurposeOfUseDTO updatedDTO = purposeOfUseService.updatePurposeOfUse(userData);
        return ResponseEntity.status(HttpStatus.OK)
                .body("Successfully updated data: " + updatedDTO.getId() + " and purpose: " + updatedDTO.getPurpose());
    }

    @DeleteMapping("/deleteEntity/{id}")
    public ResponseEntity<Object> deleteEntityById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        purposeOfUseService.deletePurposeOfUseById(id);
        return ResponseEntity.status(HttpStatus.OK).body("Successfully deleted entity with id: " + id);
    }
}
