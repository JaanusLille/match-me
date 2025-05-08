// package main.java.com.jaanus.backend.service.implementation;
package com.kood.backend.service;

import org.springframework.stereotype.Service;

import com.kood.backend.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // public User updateUserDetails(UserDTO UserData) {

    // }

}
