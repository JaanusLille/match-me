package com.kood.backend.mapper;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.User;

public interface UserMapper {
    // static because there will be only one of these methods
    public static UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }
        return UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .build();
    }

    public static User toEntity(UserDTO userDTO) {
        if (userDTO == null) {
            return null;
        }
        // User user = new User(null, null, null, null, null, null, null, null, null, null, null);
        User user = new User(null, null, null, null, null, null, null, null, null, null, null);
        user.setId(userDTO.getId());
        user.setEmail(userDTO.getEmail());
        user.setUsername(userDTO.getUsername());
        return user;
    }
}