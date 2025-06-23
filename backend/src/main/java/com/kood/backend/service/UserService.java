package com.kood.backend.service;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.Gender;
import com.kood.backend.entity.Interest;
import com.kood.backend.entity.Nationality;
import com.kood.backend.entity.Personality;
import com.kood.backend.entity.Purpose;
import com.kood.backend.entity.User;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.exceptions.NotFoundException;
import com.kood.backend.mapper.UserMapper;
import com.kood.backend.repository.GenderRepository;
import com.kood.backend.repository.NationalityRepository;
import com.kood.backend.repository.UserRepository;
import com.kood.backend.service.HelperMethods.DateUtilities;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final GenderRepository genderRepository;
    private final NationalityRepository nationalityRepository;

    private final PersonalityService personalityService;
    private final InterestService interestService;
    private final PurposeService purposeService;

    @Autowired
    private UserMapper userMapper;

    public UserService(
            UserRepository userRepository,
            GenderRepository genderRepository,

    public UserService(
            UserRepository userRepository,
            GenderRepository genderRepository,
            NationalityRepository nationalityRepository,
            PersonalityService personalityService,
            InterestService interestService,
            PurposeService purposeService) {
        this.userRepository = userRepository;
        this.genderRepository = genderRepository;
        this.nationalityRepository = nationalityRepository;
        this.personalityService = personalityService;
        this.interestService = interestService;
        this.purposeService = purposeService;
        this.purposeService = purposeService;
    }

    // // Create
    // public UserDTO createUser(UserDTO userData) {
    // User newUser = new User();
    // newUser.setBirthDate(DateUtilities.convertToLocalDate(userData.getBirthDate()));
    // newUser.setEmail(userData.getEmail());
    // newUser.setUsername(userData.getUsername());
    // newUser.setPasswordHash(userData.getPasswordHash());

    // newUser.setPersonalities(null);
    // newUser.setInterests(null);
    // newUser.setPurpose(null);
    // newUser.setGender(null);
    // newUser.setNationality(null);
    // newUser.setLocation(null);

    // String defaultImageName = ("default-user.jpg");
    // newUser.setProfileImageName(defaultImageName);

    // userRepository.save(newUser);
    // System.out.println("User saved in database");
    // UserDTO savedUser = userMapper.toCompleteDTO(newUser);

    // return savedUser;
    // }

    // Retrieve
    public User getUserById(Long id) {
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

    // Update
    @Transactional
    public UserDTO updateProfile(UserDetails userDetails, UserDTO userData) {
        User existingUser = getUserByEmail(userDetails);
        if (existingUser != null) {
            if (userData.getUsername() != null && !userData.getUsername().isBlank()) {
                String incomingUsername = userData.getUsername();
                // Check username here
                existingUser.setUsername(incomingUsername);
            }

            if (userData.getBirthDate() != null) {
                Instant incomingBirthDate = userData.getBirthDate();
                boolean checkBirthDate = DateUtilities.validateBirthdate(incomingBirthDate);
                if (checkBirthDate) {
                    existingUser.setBirthDate(incomingBirthDate);
                }
            }

            if (userData.getGenderId() != null) {
                Long incomingGender = userData.getGenderId();
                Optional<Gender> checkGender = genderRepository.findById(incomingGender);
                if (checkGender.isPresent()) {
                    existingUser.setGender(checkGender.get());
                }
            }

            if (userData.getNationalityId() != null) {
                Long incomingNationality = userData.getNationalityId();
                Optional<Nationality> checkNationality = nationalityRepository.findById(incomingNationality);
                if (checkNationality.isPresent()) {
                    existingUser.setNationality(checkNationality.get());
                }
            }

            if (userData.getPersonalityIds() != null && !userData.getPersonalityIds().isEmpty()) {
                Set<Personality> incomingPersonalities = personalityService
                        .getPersonalitiesByIds(userData.getPersonalityIds());

                existingUser.setPersonalities(incomingPersonalities);
            }

            if (userData.getInterestIds() != null && !userData.getInterestIds().isEmpty()) {
                Set<Interest> incomingInterests = interestService.getInterestsByIds(userData.getInterestIds());
                existingUser.setInterests(incomingInterests);
            }

            if (userData.getPurposeId() != null) {
                Purpose incomingPurposes = purposeService.getPurposeById(userData.getPurposeId());
                existingUser.setPurpose(incomingPurposes);
            }

            if (userData.getProfileImageName() != null) {
                // check this string as well
                existingUser.setProfileImageName(userData.getProfileImageName());
            }

            if (userData.getUserDescription() != null) {
                existingUser.setUserDescription(userData.getUserDescription());
            }

            userRepository.save(existingUser);
            System.out.println("User data updated in database for id: " + existingUser.getId());
            UserDTO savedUser = userMapper.toFullDTO(existingUser);
            return savedUser;
        } else {
            throw new UsernameNotFoundException("User with email :" + userData.getEmail() + " - not found");
        }
    }

    // @Transactional
    // public UserDTO updateUserLocationId(LocationDTO locationData) {
    // return
    // }

    // Delete
    public void deleteUserById(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
        } else {
            throw new NotFoundException("No User found with the id: " + id);
        }
    }
}
