package com.kood.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.dto.AuthDTOs.LoginDTO;
import com.kood.backend.dto.AuthDTOs.RegisterDTO;
import com.kood.backend.entity.Gender;
import com.kood.backend.entity.MatchingFilter;
import com.kood.backend.entity.User;
import com.kood.backend.exceptions.EmailAlreadyExistsException;
import com.kood.backend.exceptions.EmailNotFoundException;
import com.kood.backend.exceptions.UsernameAlreadyExistsException;
import com.kood.backend.exceptions.UsernameAndEmailAlreadyExistException;
import com.kood.backend.repository.AuthRepository;
import com.kood.backend.repository.GenderRepository;
import com.kood.backend.repository.UserRepository;
import com.kood.backend.service.HelperMethods.DateUtilities;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final AuthRepository authRepository;
    private final GenderRepository genderRepository;

    public AuthService(UserRepository userRepository, AuthRepository authRepository,
            GenderRepository genderRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.authRepository = authRepository;
        this.genderRepository = genderRepository;
    }

    // public User registerUser(String email, String username, String rawPassword) {
    public User registerUser(RegisterDTO userData) {
        if ((userRepository.existsByEmail(userData.getEmail())) && (userRepository.existsByUsername(userData.getUsername()))) {
            throw new UsernameAndEmailAlreadyExistException("This username and this email are already registered.");
        }
        if (userRepository.existsByEmail(userData.getEmail())) {
            throw new EmailAlreadyExistsException("This email is already registered.");
        }
        if (userRepository.existsByUsername(userData.getUsername())) {
            throw new UsernameAlreadyExistsException("This username is already registered.");
        }

        String hashedPassword = passwordEncoder.encode(userData.getPassword());
        User user = new User();

        // ------------ RegisterDTO fields: -------------------------
        user.setEmail(userData.getEmail());
        user.setUsername(userData.getUsername());
        user.setPasswordHash(hashedPassword);
        user.setBirthDate(DateUtilities.convertToLocalDate(userData.getBirthDate()));

        if (userData.getGenderId() != null) {
            Gender gender = genderRepository.findById(userData.getGenderId())
                .orElseThrow(() -> new RuntimeException("Gender not found with id: " + userData.getGenderId()));
            user.setGender(gender);
        } else {
            user.setGender(null);
        }

        // -----------------------------------------------------------
        String defaultImageName = ("default-user.jpg");
        user.setProfileImageName(defaultImageName);

        user.setPersonalities(null);
        user.setInterests(null);
        user.setPurpose(null);
        user.setNationality(null);
        user.setLocation(null);


        // User user = new User(null, username, email, null, null, null, null, hashedPassword, null, null, null, null,
        //         null, null);

        MatchingFilter filter = new MatchingFilter();
        filter.setUser(user);
        user.setMatchingFilter(filter);

        filter.setMatch_limit(9);
        filter.setGenderPreference("lookingforall");
        filter.setInterestScore(1);
        filter.setPersonalityScore(1);
        filter.setPurposeScore(1);
        filter.setHighestAge(null);
        filter.setLowestAge(null);

        return userRepository.save(user);
    }

    public MatchingFilter getMatchingFilterByUserId(Long userId) {
        try {
            Optional<MatchingFilter> optionalFilter = authRepository.findByUserId(userId);
            return optionalFilter.orElse(null); // returns null if not found
        } catch (Exception e) {
            return null;
        }
    }

    public User loginUser(LoginDTO loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new EmailNotFoundException("Invalid email or the e-mail does not exist"));

        boolean passwordMatches = passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash());
        if (!passwordMatches) {
            throw new RuntimeException("Invalid password.");
        }

        return user;
    }

    public User findUserByEmail(String email) {
        return userRepository.findUserByEmail(email);
    }

}