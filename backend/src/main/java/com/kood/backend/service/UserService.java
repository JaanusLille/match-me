package com.kood.backend.service;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.User;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.exceptions.NotFoundException;
import com.kood.backend.mapper.UserMapper;
import com.kood.backend.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Create
    public void createUser(UserDTO newUser) {
        if (newUser.getPurpose() != null) {
            User createdUser = new User();
            createdUser.setPurpose(newUser.getPurpose());
            userRepository.save(createdUser);
        } else {
            throw new NotFoundException("User is null or missing, please add a valid <String> in your request");
        }
    }

    // Retrieve
    public UserDTO getUserById(Long id) {
        Optional<User> existingUser = userRepository.findById(id);
        if (existingUser.isPresent()) {
            UserDTO foundUserDTO = UserMapper.toDTO(existingUser.get());
            return foundUserDTO;
        }
        throw new BadRequestException("User with the id: " + id + "not found.");
    }

    // Update
    @Transactional
    public UserDTO updateUserDetails(UserDetails userDetails, UserDTO userData) {
        Optional<User> existingUser = userRepository.findByEmail(userDetails.getUsername()); //
        System.out.println("Found by email");
        if (existingUser.isPresent()) {
            User updatedUser = existingUser.get();
            updatedUser.setUsername(userData.getUsername());
            updatedUser.setEmail(userData.getEmail());
            updatedUser.setAge(userData.getAge());
            updatedUser.setPersonalities(userData.getPersonalities());
            updatedUser.setInterests(userData.getInterests());
            updatedUser.setLocation(userData.getLocation());
            updatedUser.setPurpose(userData.getPurpose());
            updatedUser.setSentMessages(userData.getSentMessages());
            updatedUser.setOutgoingConnections(userData.getOutgoingConnections());
            updatedUser.setIncomingConnections(userData.getIncomingConnections());

            userRepository.save(updatedUser);
            System.out.println("User saved in database");
            UserDTO savedUser = UserMapper.toDTO(updatedUser);
            System.out.println("User mapped to DTO and is being returned");
            return savedUser;
        } else {
            throw new UsernameNotFoundException("User with email :" + userData.getEmail() + " - not found");
        }
    }

    // Delete
    public void deleteUserById(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
        } else {
            throw new NotFoundException("No User found with the id: " + id);
        }
    }
}
