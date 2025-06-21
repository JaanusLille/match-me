package com.kood.backend.mapper;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.dto.ControllerDTOs.UserMeBioDTO;
import com.kood.backend.dto.ControllerDTOs.UserMeDTO;
import com.kood.backend.entity.User;

public interface UserMapper {
    User toEntity(UserDTO userDTO);

    UserDTO toDTO(User user);

    UserDTO toCompleteDTO(User user);

    UserMeDTO toMeDTO(User user);

    UserMeBioDTO toBioDTO(User user);
    // These are like the rules of using this mapper, if these three methods do not
    // exist it will not compile and it must be exactly and only these methods
}




// package com.kood.backend.mapper;

// import com.kood.backend.dto.UserDTO;
// import com.kood.backend.entity.User;

// public interface UserMapper {
//     // static because there will be only one of these methods
//     public static UserDTO toDTO(User user) {
//         if (user == null) {
//             return null;
//         }
//         return UserDTO.builder()
//                 .id(user.getId())
//                 .email(user.getEmail())
//                 .username(user.getUsername())
//                 .build();
//     }

//     public static User toEntity(UserDTO userDTO) {
//         if (userDTO == null) {
//             return null;
//         }
//         // User user = new User(null, null, null, null, null, null, null, null, null, null, null);
//         User user = new User(null, null, null, null, null, null, null, null, null, null, null);
//         user.setId(userDTO.getId());
//         user.setEmail(userDTO.getEmail());
//         user.setUsername(userDTO.getUsername());
//         return user;
//     }
// }