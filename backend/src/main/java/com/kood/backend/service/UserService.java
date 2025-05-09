// package main.java.com.jaanus.backend.service.implementation;
package com.kood.backend.service;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.User;
import com.kood.backend.mapper.UserMapper;
import com.kood.backend.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("No user with id:" + id));
    }

    public UserDTO updateUserDetails(UserDetails userDetails, UserDTO userData) {
        Optional<User> existingUser = userRepository.findByEmail(userDetails.getUsername()); //
        if (existingUser.isPresent()) {
            User updatedUser = existingUser.get();
            updatedUser.setUsername(userData.getUsername());
            updatedUser.setEmail(userData.getEmail());
            userRepository.save(updatedUser);
            UserDTO savedUser = UserMapper.toDTO(updatedUser);
            return savedUser;
        } else {
            throw new UsernameNotFoundException("User with email :" + userData.getEmail() + " - not found");
        }
    }
}
