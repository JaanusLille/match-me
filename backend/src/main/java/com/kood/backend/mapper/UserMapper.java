package com.kood.backend.mapper;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.dto.UserControllerDTOs.UserBioDTO;
import com.kood.backend.dto.UserControllerDTOs.UserFullDTO;
import com.kood.backend.dto.UserControllerDTOs.UserProfileDTO;
import com.kood.backend.dto.UserControllerDTOs.UserSmallDTO;
import com.kood.backend.entity.User;

public interface UserMapper {
    User toEntity(UserDTO userDTO);

    UserDTO toDTO(User user);

    UserSmallDTO toSmallDTO(User user);

    UserBioDTO toBioDTO(User user);

    UserProfileDTO toProfileDTO(User user);

    UserFullDTO toFullDTO(User user);
    // These are like the rules of using this mapper, if these three methods do not
    // exist it will not compile and it must be exactly and only these methods
}