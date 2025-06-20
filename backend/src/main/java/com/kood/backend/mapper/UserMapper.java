package com.kood.backend.mapper;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.User;

public interface UserMapper {
    User toEntity(UserDTO userDTO);

    UserDTO toDTO(User user);

    UserDTO toCompleteDTO(User user);

    UserDTO toMeDTO(User user);

    UserDTO toBioDTO(User user);
    // These are like the rules of using this mapper, if these three methods do not
    // exist it will not compile and it must be exactly and only these methods
}