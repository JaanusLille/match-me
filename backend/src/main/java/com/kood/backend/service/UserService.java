package com.kood.backend.service;

import java.util.Optional;
import java.util.Set;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.Interest;
import com.kood.backend.entity.Personality;
import com.kood.backend.entity.PurposeOfUse;
import com.kood.backend.entity.User;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.exceptions.NotFoundException;
import com.kood.backend.mapper.UserMapper;
import com.kood.backend.repository.UserRepository;

@Service
public class UserService {

    private final PurposeOfUseService purposeOfUseService;
    private final InterestService interestService;
    private final UserRepository userRepository;
    private final PersonalityService personalityService;

    public UserService(UserRepository userRepository, PersonalityService personalityService,
            InterestService interestService, PurposeOfUseService purposeOfUseService) {
        this.userRepository = userRepository;
        this.personalityService = personalityService;
        this.interestService = interestService;
        this.purposeOfUseService = purposeOfUseService;
    }

    // Create
    public UserDTO createUser(UserDTO userData) {
        User newUser = new User();
        // newUser.setBirthDate(DateUtilities.convertToLocalDate(userData.getBirthDate()));
        newUser.setBirthDate(userData.getBirthDate());
        newUser.setEmail(userData.getEmail());
        newUser.setUsername(userData.getUsername());
        newUser.setPasswordHash(userData.getPasswordHash());

        System.out.println("Setting personalities");
        Set<Personality> userPersonalities = personalityService.getAllPersonalities(userData.getPersonalities());
        newUser.setPersonalities(userPersonalities);
        System.out.println("Setting interests");
        Set<Interest> userInterests = interestService.getAllInterests(userData.getInterests());
        newUser.setInterests(userInterests);
        System.out.println("Setting purposes");
        Set<PurposeOfUse> userPurposesOfUse = purposeOfUseService.getAllPurposesOfUse(userData.getPurposes());
        newUser.setPurposes(userPurposesOfUse);

        userRepository.save(newUser);
        System.out.println("User saved in database");
        UserDTO savedUser = UserMapper.toDTO(newUser);

        return savedUser;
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



    public User getRealUserById(Long id) {
        Optional<User> existingUser = userRepository.findById(id);
        if (existingUser.isPresent()) {
            User foundUser = existingUser.get();
            return foundUser;
        }
        throw new BadRequestException("User with the id: " + id + "not found.");
    }

    public void getUserByIdCheck(Long id) {
        Optional<User> existingUser = userRepository.findById(id);
        if (existingUser.isPresent()) {
            throw new BadRequestException("User with the id: " + id + "already exists.");
        }
    }

    public User getUserByEmail(UserDetails userDetails) {
        Optional<User> existingUser = userRepository.findByEmail(userDetails.getUsername());
        if (existingUser.isPresent()) {
            User foundUser = existingUser.get();
            return foundUser;
        } else {
            throw new NotFoundException(
                    "No user found in the database with the credentials: " + userDetails.getUsername());
        }
    }

    public User getMockUserByEmail(String email) {
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            User foundUser = existingUser.get();
            return foundUser;
        } else {
            throw new NotFoundException(
                    " No MockUser found in the database with the credentials: " + email);
        }
    }

    public User getUserByOnlyEmailString(String email) {
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            User foundUser = existingUser.get();
            return foundUser;
        } else {
            throw new NotFoundException(
                    "No user found in the database with the email: " + email);
        }
    }

    // Update
    @Transactional
    public UserDTO updateUserDetails(UserDetails userDetails, UserDTO userData) {
        Optional<User> existingUser = userRepository.findByEmail(userDetails.getUsername()); //
        System.out.println("Finished looking for existing User by email");
        if (existingUser.isPresent()) {
            System.out.println("Found by email");
            User updatedUser = existingUser.get();
            updatedUser.setUsername(userData.getUsername());
            updatedUser.setEmail(userData.getEmail());
            System.out.println("Setting personalities");
            Set<Personality> userPersonalities = personalityService.getAllPersonalities(userData.getPersonalities());
            updatedUser.setPersonalities(userPersonalities);
            System.out.println("Setting interests");
            Set<Interest> userInterests = interestService.getAllInterests(userData.getInterests());
            updatedUser.setInterests(userInterests);
            System.out.println("Setting purposes");
            Set<PurposeOfUse> userPurposesOfUse = purposeOfUseService.getAllPurposesOfUse(userData.getPurposes());
            updatedUser.setPurposes(userPurposesOfUse);

            userRepository.save(updatedUser);
            System.out.println("User saved in database");
            UserDTO savedUser = UserMapper.toDTO(updatedUser);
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
