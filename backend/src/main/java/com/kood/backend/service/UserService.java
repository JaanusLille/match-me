// package main.java.com.jaanus.backend.service.implementation;
package com.kood.backend.service;

import org.springframework.stereotype.Service;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.User;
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

    public UserDTO updateUserDetails(UserDTO userData) {
        return userData;
    }
}
