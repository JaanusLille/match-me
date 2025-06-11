package com.kood.backend.mapper;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.User;
import com.kood.backend.service.GenderService;
import com.kood.backend.service.NationalityService;

public class UserMapperImpl implements UserMapper {

    private final GenderService genderService;
    private final NationalityService nationalityService;

    public UserMapperImpl(GenderService genderService, NationalityService nationalityService) {
        this.genderService = genderService;
        this.nationalityService = nationalityService;
    }

    @Override
    public UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }
        return UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .build();
    }

    public UserDTO toCompleteDTO(User user) {
        if (user == null) {
            return null;
        }
        return UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .gender(user.getGender().toString())
                .nationality(user.getNationality().toString())
                .personalities(user.getPersonalities())
                .interests(user.getInterests())
                .purposes(user.getPurposes())
                .build();
    }

    @Override
    public User toEntity(UserDTO userDTO) {
        if (userDTO == null) {
            return null;
        }
        User user = new User(null, null, null, null, null, null, null, null, null, null, null, null);
        user.setId(userDTO.getId());
        user.setEmail(userDTO.getEmail());
        user.setUsername(userDTO.getUsername());
        user.setGender(genderService.getGenderByName(userDTO.getGender()));
        user.setNationality(nationalityService.getNationalityByName(userDTO.getNationality()));
        user.setPersonalities(userDTO.getPersonalities());
        user.setInterests(userDTO.getInterests());
        user.setPurposes(userDTO.getPurposes());
        user.setLocation(userDTO.getLocation());

        return user;
    }
}
