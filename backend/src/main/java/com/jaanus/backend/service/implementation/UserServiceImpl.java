package com.jaanus.backend.service.implementation;

import com.jaanus.backend.entity.User;
import com.jaanus.backend.repository.UserRepository;
import com.jaanus.backend.security.JwtUtil;
import com.jaanus.backend.service.UserService;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.jaanus.backend.dto.LoginRequest;
import com.jaanus.backend.exceptions.EmailAlreadyExistsException;
import com.jaanus.backend.exceptions.InvalidEmailOrPassword;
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

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public String registerUser(String email, String username, String rawPassword) {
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
        userRepository.save(user);
        return jwtUtil.generateToken(user.getEmail());
    }


    @Override
    public String loginUser(String email, String rawPassword) {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            throw new InvalidEmailOrPassword("Invalid email or password");
        }

        User user = optionalUser.get();

        boolean passwordMatches = passwordEncoder.matches(rawPassword, user.getPasswordHash());

        if (!passwordMatches) {
            throw new InvalidEmailOrPassword("Invalid email or password");
        }

        return jwtUtil.generateToken(user.getEmail());
    }

}
