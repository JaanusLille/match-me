package com.kood.backend.mapper;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.dto.UserControllerDTOs.UserBioDTO;
import com.kood.backend.dto.UserControllerDTOs.UserFullDTO;
import com.kood.backend.dto.UserControllerDTOs.UserProfileDTO;
import com.kood.backend.dto.UserControllerDTOs.UserSmallDTO;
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

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserMapperImpl implements UserMapper {

    private final GenderService genderService;
    private final InterestService interestService;
    private final NationalityService nationalityService;
    private final PurposeService purposeService;
    private final PersonalityService personalityService;
    private final LocationService locationService;
    private final AuthService authService;

    @Override
    public UserDTO toDTO(User user) { // This will return full object anyway because Lombok and Jackson auto-serialize
                                      // it
        UserDTO.UserDTOBuilder builder = UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername());
        builder.profileImageName(user.getProfileImageName());
        return builder.build();
    }

    @Override
    public UserSmallDTO toSmallDTO(User user) {
        UserSmallDTO.UserSmallDTOBuilder builder = UserSmallDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .profileImageName(user.getProfileImageName());
        return builder.build();
    }

    @Override
    public UserProfileDTO toProfileDTO(User user) {
        UserProfileDTO.UserProfileDTOBuilder builder = UserProfileDTO.builder()
                .id(user.getId())
                .userDescription(user.getUserDescription());
        return builder.build();
    }

    @Override
    public UserBioDTO toBioDTO(User user) {
        UserBioDTO.UserBioDTOBuilder builder = UserBioDTO.builder()
                .id(user.getId());

        if (user.getBirthDate() != null) {
            builder.birthDate(user.getBirthDate());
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
    public UserFullDTO toFullDTO(User user) {
        UserFullDTO.UserFullDTOBuilder builder = UserFullDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .lastSeen(user.getLastSeen())
                .profileImageName(user.getProfileImageName())
                .userDescription(user.getUserDescription());

        if (user.getBirthDate() != null) {
            builder.birthDate(user.getBirthDate());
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
                userDTO.getBirthDate(),
                userDTO.getLastSeen(),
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
                purposeService.getPurposeById(userDTO.getPurposeId()),
                userDTO.getUserDescription());
        return user;
    }
}
