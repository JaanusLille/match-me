package com.kood.backend.dto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.kood.backend.entity.ChatMessage;
import com.kood.backend.entity.Connection;
import com.kood.backend.entity.Interest;
import com.kood.backend.entity.UserLocationData;
import com.kood.backend.entity.Personality;
import com.kood.backend.entity.PurposeOfUse;
import com.kood.backend.entity.UserActivity;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class UserDTO {
    // Builder for other DTOs that might have more fields for ease of use?
    // Seems neat to use
    // Putting here only the fields that the user themselves can update
    private Long id;

    private String username;

    @Email(message = "Email format is invalid")
    private String email;

    private String passwordHash;

    private String birthDate;

    private String gender;

    private String nationality;

    @Builder.Default // This sets a default value of newHashSet incase it isn't called when building,
                     // IF you do not use Builder.default then, if it is missing it will be null
    private Set<Personality> personalities = new HashSet<>();

    @Builder.Default
    private UserLocationData location = new UserLocationData();

    @Builder.Default
    private Set<Interest> interests = new HashSet<>();

    @Builder.Default
    private Set<PurposeOfUse> purposes = new HashSet<>();

    @Builder.Default
    private List<ChatMessage> sentMessages = new ArrayList<>();

    @Builder.Default
    private List<Connection> outgoingConnections = new ArrayList<>();

    @Builder.Default
    private List<Connection> incomingConnections = new ArrayList<>();

    @Builder.Default
    private UserActivity activity = new UserActivity();
}
