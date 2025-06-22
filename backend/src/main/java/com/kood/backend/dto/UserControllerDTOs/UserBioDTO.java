package com.kood.backend.dto.UserControllerDTOs;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class UserBioDTO {
    // Builder for other DTOs that might have more fields for ease of use?
    // Seems neat to use
    // Putting here only the fields that the user themselves can update
    private Long id;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", timezone = "UTC")
    private Instant birthDate;

    private Long genderId;

    private Long nationalityId;

    private Long purposeId;

    private Long locationId;
    // unsure where to keep this as a transportation vehicle
    private Long namedLocationId;

    @Builder.Default // This sets a default value of newHashSet incase it isn't called when building,
                     // IF you do not use Builder.default then, if it is missing it will be null
    private Set<Long> personalityIds = new HashSet<>();

    @Builder.Default
    private Set<Long> interestIds = new HashSet<>();
}
