package com.kood.backend.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.kood.backend.entity.ChatMessage;
import com.kood.backend.entity.Connection;
import com.kood.backend.entity.Interest;
// import com.kood.backend.entity.UserLocationData;
import com.kood.backend.entity.Personality;
import com.kood.backend.entity.PurposeOfUse;
import com.kood.backend.entity.UserActivity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

    @NotNull
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Email format is invalid")
    private String email;

    @NotBlank(message = "Password is required")
    private String passwordHash;

    // private String birthDate;
    private LocalDate birthDate;

    private String gender;

    @Builder.Default // This sets a default value of newHashSet incase it isn't called when building,
                     // IF you do not use Builder.default then, if it is missing it will be null
    private Set<Personality> personalities = new HashSet<>();

    // @Builder.Default
    // private Set<UserLocationData> location = new HashSet<>();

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
