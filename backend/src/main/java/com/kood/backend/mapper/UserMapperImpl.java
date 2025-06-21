package com.kood.backend.mapper;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.dto.ControllerDTOs.UserMeBioDTO;
import com.kood.backend.dto.ControllerDTOs.UserMeDTO;
import com.kood.backend.entity.Interest;
import com.kood.backend.entity.Personality;
import com.kood.backend.entity.User;
import com.kood.backend.service.AuthService;
import com.kood.backend.service.GenderService;
import com.kood.backend.service.InterestService;
import com.kood.backend.service.LocationService;
import com.kood.backend.service.NationalityService;
import com.kood.backend.service.PersonalityService;
import com.kood.backend.service.PurposeService;
import com.kood.backend.service.HelperMethods.DateUtilities;

@Component
public class UserMapperImpl implements UserMapper {

    private final GenderService genderService;
    private final InterestService interestService;
    private final NationalityService nationalityService;
    private final PurposeService purposeOfUseService;
    private final PersonalityService personalityService;
    private final LocationService locationService;
    private final AuthService authService;

    public UserMapperImpl(GenderService genderService, InterestService interestService,
            NationalityService nationalityService,
            PurposeService purposeOfUseService, PersonalityService personalityService,
            LocationService locationService, AuthService authService) {
        this.genderService = genderService;
        this.interestService = interestService;
        this.nationalityService = nationalityService;
        this.purposeOfUseService = purposeOfUseService;
        this.personalityService = personalityService;
        this.locationService = locationService;
        this.authService = authService;
    }

    @Override
    public UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .build();
    }

    public UserDTO toCompleteDTO(User user) {
        if (user == null) {
            return null;
        }

        UserDTO.UserDTOBuilder builder = UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername());

        if (user.getBirthDate() != null) {
            builder.birthDate(user.getBirthDate().toString());
        }
        if (user.getGender() != null) {
            builder.genderId(user.getGender().getId());
        }
        if (user.getNationality() != null) {
            builder.nationalityId(user.getNationality().getId());
        }
        if (user.getPersonalities() != null && !user.getPersonalities().isEmpty()) {
            Set<Long> personalityIds = user.getPersonalities().stream()
                    .map(Personality::getId)
                    .collect(Collectors.toSet());
            builder.personalityIds(personalityIds);
        }
        if (user.getInterests() != null && !user.getInterests().isEmpty()) {
            Set<Long> interestIds = user.getInterests().stream()
                    .map(Interest::getId)
                    .collect(Collectors.toSet());
            builder.interestIds(interestIds);
        }
        if (user.getPurpose() != null) {
            builder.purposeId(user.getPurpose().getId());
        }

        builder.profileImageName(user.getProfileImageName());

        return builder.build();
    }

    public UserMeDTO toMeDTO(User user) {
        UserMeDTO.UserMeDTOBuilder builder = UserMeDTO.builder()
                .id(user.getId())
                .username(user.getUsername());
        builder.profileImageName(user.getProfileImageName());
        return builder.build();
    }

    public UserMeBioDTO toBioDTO(User user) {
        UserMeBioDTO.UserMeBioDTOBuilder builder = UserMeBioDTO.builder()
                .id(user.getId());

        if (user.getBirthDate() != null) {
            builder.birthDate(user.getBirthDate().toString());
        }
        if (user.getGender() != null) {
            builder.genderId(user.getGender().getId());
        }
        if (user.getNationality() != null) {
            builder.nationalityId(user.getNationality().getId());
        }

        if (user.getPersonalities() != null && !user.getPersonalities().isEmpty()) {
            Set<Long> personalityIds = user.getPersonalities().stream()
                    .map(Personality::getId)
                    .collect(Collectors.toSet());
            builder.personalityIds(personalityIds);
        }

        if (user.getInterests() != null && !user.getInterests().isEmpty()) {
            Set<Long> interestIds = user.getInterests().stream()
                    .map(Interest::getId)
                    .collect(Collectors.toSet());
            builder.interestIds(interestIds);
        }

        if (user.getPurpose() != null) {
            builder.purposeId(user.getPurpose().getId());
        }
        if (user.getLocation() != null) {
            builder.locationId(user.getLocation().getId());
        }

        return builder.build();
    }

    @Override
    public User toEntity(UserDTO userDTO) {
        if (userDTO == null) {
            return null;
        }
        User user = new User(
                userDTO.getId(),
                userDTO.getUsername(),
                userDTO.getEmail(),
                DateUtilities.convertToLocalDate(userDTO.getBirthDate()),
                DateUtilities.convertToLocalDateTime(userDTO.getLastSeen()),
                genderService.getGenderById(userDTO
                        .getGenderId()),
                nationalityService.getNationalityById(userDTO
                        .getNationalityId()),
                userDTO.getPasswordHash(),
                userDTO.getProfileImageName(),
                personalityService.getPersonalitiesByIds(userDTO.getPersonalityIds()),
                locationService.getUserLocationById(userDTO.getId()),
                interestService.getInterestsByIds(userDTO.getInterestIds()),
                authService.getMatchingFilterByUserId(userDTO.getId()),
                purposeOfUseService.getPurposeById(userDTO.getPurposeId()));
        return user;
    }
}
