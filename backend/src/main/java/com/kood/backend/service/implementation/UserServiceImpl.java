// package main.java.com.jaanus.backend.service.implementation;
package com.jaanus.backend.service.implementation;

import com.jaanus.backend.entity.User;
import com.jaanus.backend.repository.UserRepository;
import com.jaanus.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.jaanus.backend.dto.LoginRequest;
import com.jaanus.backend.exceptions.EmailAlreadyExistsException;
import com.jaanus.backend.exceptions.UsernameAlreadyExistsException;
import com.jaanus.backend.exceptions.UsernameAndEmailAlreadyExistException;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public User registerUser(String email, String username, String rawPassword) {
        if ((userRepository.existsByEmail(email)) && (userRepository.existsByUsername(username))) {
            throw new UsernameAndEmailAlreadyExistException("This username and this email are already registered.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("This email is already registered.");
        }
        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyExistsException("This username is already registered.");
        }

        String hashedPassword = passwordEncoder.encode(rawPassword);
        User user = new User(email, username, hashedPassword);
        return userRepository.save(user);
    }

    @Override
    public User loginUser(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("Wrong username or password"));

        if (user == null) {
            throw new RuntimeException("User not found.");
        }

        boolean passwordMatches = BCrypt.checkpw(loginRequest.getPassword(), user.getPasswordHash());
        if (!passwordMatches) {
            throw new RuntimeException("Invalid password.");
        }

        return user;
    }
}
