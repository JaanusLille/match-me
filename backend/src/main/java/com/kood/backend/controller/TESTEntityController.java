package com.kood.backend.controller;

import java.util.Set;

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

import com.kood.backend.dto.ChatMessageDTO;
import com.kood.backend.dto.InterestDTO;
import com.kood.backend.dto.PersonalityDTO;
import com.kood.backend.dto.PurposeOfUseDTO;
import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.Personality;
import com.kood.backend.service.*;

//////////////////////////////////////// THIS IS FOR TESTING ONLY, REMOVE WHEN BACKEND IS FUNCTIONAL
@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "http://localhost:3000") // Allow frontend dev server
public class TESTEntityController {

    private final InterestService interestService;

    private final PersonalityService personalityService;

    private final PurposeOfUseService purposeOfUseService;

    private final UserService userService;
    private final ChatMessageService chatMessageService;

    public TESTEntityController(UserService userService, ChatMessageService chatMessageService,
            PurposeOfUseService purposeOfUseService, PersonalityService personalityService,
            InterestService interestService) {
        this.userService = userService;
        this.chatMessageService = chatMessageService;
        this.purposeOfUseService = purposeOfUseService;
        this.personalityService = personalityService;
        this.interestService = interestService;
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
            @RequestBody InterestDTO userData) {
        System.err.println("Creating entities");
        interestService.createInterest(userData);
        return ResponseEntity.status(HttpStatus.OK).body("Successfully created entity data");
    }

    @PostMapping("/createEntities")
    public ResponseEntity<Object> createEntityDetails(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Set<InterestDTO> userData) {
        System.err.println("Creating entities");
        interestService.createInterest(userData);
        return ResponseEntity.status(HttpStatus.OK).body("Successfully created entities data");
    }

    @PostMapping("/createUser")
    public ResponseEntity<Object> createUserDetails(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UserDTO userData) {
        System.err.println("Updating user data inside @ entity controller");
        userService.updateUserDetails(userDetails, userData);
        return ResponseEntity.status(HttpStatus.OK)
                .body("Successfully created user with multiple fields with the id: " + userData.getId());
    }

    @GetMapping("/getEntity/{id}")
    public ResponseEntity<Object> getEntityById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        ChatMessageDTO receivedDTO = chatMessageService.getChatMessageById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body("Retrieved from database with id: " + receivedDTO.getId() + " and TimeStamp: "
                        + receivedDTO.getTimestamp() + " and content: " + receivedDTO.getContent()
                        + receivedDTO.getRecipientId() + receivedDTO.getSenderId());
    }

    @PutMapping("/updateEntity")
    public ResponseEntity<Object> updateEntityDetails(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody ChatMessageDTO userData) {
        ChatMessageDTO updatedDTO = chatMessageService.updateChatMessage(userData);
        return ResponseEntity.status(HttpStatus.OK)
                .body("Successfully updated data: " + updatedDTO.getId() + " and ChatMessage: "
                        + updatedDTO.getTimestamp());
    }

    @DeleteMapping("/deleteEntity/{id}")
    public ResponseEntity<Object> deleteEntityById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        chatMessageService.deleteChatMessageById(id);
        return ResponseEntity.status(HttpStatus.OK).body("Successfully deleted entity with id: " + id);
    }
}
