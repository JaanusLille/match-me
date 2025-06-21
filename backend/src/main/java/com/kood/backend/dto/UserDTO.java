package com.kood.backend.dto;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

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

    private Instant birthDate;

    private Instant lastSeen;

    private Long genderId;

    private Long nationalityId;

    private Long purposeId;

    private Long locationId;

    private Long namedLocationId;

    private String profileImageName;

    @Builder.Default // This sets a default value of newHashSet incase it isn't called when building,
                     // IF you do not use Builder.default then, if it is missing it will be null
    private Set<Long> personalityIds = new HashSet<>();

    @Builder.Default
    private Set<Long> interestIds = new HashSet<>();

    @Builder.Default
    private Set<Long> chatMessageIds = new HashSet<>();

    @Builder.Default
    private Set<Long> outgoingConnectionIds = new HashSet<>();

    @Builder.Default
    private Set<Long> incomingConnectionIds = new HashSet<>();
}
