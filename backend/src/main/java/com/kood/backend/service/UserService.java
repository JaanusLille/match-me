package com.kood.backend.service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.Gender;
import com.kood.backend.entity.Interest;
import com.kood.backend.entity.Nationality;
import com.kood.backend.entity.Personality;
import com.kood.backend.entity.PurposeOfUse;
import com.kood.backend.entity.User;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.exceptions.NotFoundException;
import com.kood.backend.mapper.UserMapper;
import com.kood.backend.repository.GenderRepository;
import com.kood.backend.repository.InterestRepository;
import com.kood.backend.repository.NationalityRepository;
import com.kood.backend.repository.PersonalityRepository;
import com.kood.backend.repository.PurposeOfUseRepository;
import com.kood.backend.repository.UserRepository;
import com.kood.backend.service.HelperMethods.DateUtilities;

@Service
public class UserService {

    private final PurposeOfUseService purposeOfUseService;
    private final InterestService interestService;
    private final UserRepository userRepository;
    private final GenderRepository genderRepository;
    private final NationalityRepository nationalityRepository;
    private final PersonalityRepository personalityRepository;
    private final InterestRepository interestRepository;
    private final PurposeOfUseRepository purposeOfUseRepository;
    private final PurposeOfUseService purposeOfUseService;
    private final InterestService interestService;
    private final PersonalityService personalityService;

    public UserService(UserRepository userRepository, GenderRepository genderRepository,
            NationalityRepository nationalityRepository, PersonalityRepository personalityRepository,
            InterestRepository interestRepository, PurposeOfUseRepository purposeOfUseRepository,
            PersonalityService personalityService,
            InterestService interestService, PurposeOfUseService purposeOfUseService) {
        this.userRepository = userRepository;
        this.genderRepository = genderRepository;
        this.nationalityRepository = nationalityRepository;
        this.personalityRepository = personalityRepository;
        this.interestRepository = interestRepository;
        this.purposeOfUseRepository = purposeOfUseRepository;
        this.personalityService = personalityService;
        this.interestService = interestService;
        this.purposeOfUseService = purposeOfUseService;
    }

    // Create
    public UserDTO createUser(UserDTO userData) {
        User newUser = new User();
        newUser.setBirthDate(DateUtilities.convertToLocalDate(userData.getBirthDate()));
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

            if (userData.getGender() != null && !userData.getGender().isBlank()) {
                String incomingGender = userData.getGender();
                Optional<Gender> checkGender = genderRepository.findByName(incomingGender);
                if (checkGender.isPresent()) {
                    existingUser.setGender(checkGender.get());
                }
            }

            if (userData.getNationality() != null && !userData.getNationality().isBlank()) {
                String incomingNationality = userData.getNationality();
                Optional<Nationality> checkNationality = nationalityRepository.findByName(incomingNationality);
                if (checkNationality.isPresent()) {
                    existingUser.setNationality(checkNationality.get());
                }
            }

            if (userData.getPersonalities() != null && !userData.getPersonalities().isEmpty()) {
                Set<Personality> incomingPersonalities = userData.getPersonalities();
                Set<Personality> updatedPersonalities = new HashSet<>();
                for (Personality p : incomingPersonalities) {
                    Optional<Personality> checkPersonality = personalityRepository.findByName(p.getName());
                    if (checkPersonality.isPresent()) {
                        updatedPersonalities.add(checkPersonality.get());
                    }
                }
                if (!updatedPersonalities.isEmpty()) {
                    existingUser.setPersonalities(updatedPersonalities);
                }
            }

            if (userData.getInterests() != null && !userData.getInterests().isEmpty()) {
                Set<Interest> incomingInterests = userData.getInterests();
                Set<Interest> updatedInterests = new HashSet<>();
                for (Interest i : incomingInterests) {
                    Optional<Interest> checkInterest = interestRepository.findByName(i.getName());
                    if (checkInterest.isPresent()) {
                        updatedInterests.add(checkInterest.get());
                    }
                }
                if (!updatedInterests.isEmpty()) {
                    existingUser.setInterests(updatedInterests);
                }
            }

            if (userData.getPurposes() != null && !userData.getPurposes().isEmpty()) {
                Set<PurposeOfUse> incomingPurposesOfUse = userData.getPurposes();
                Set<PurposeOfUse> updatedPurposesOfUse = new HashSet<>();
                for (PurposeOfUse p : incomingPurposesOfUse) {
                    Optional<PurposeOfUse> checkPurposeOfUse = purposeOfUseRepository.findByName(p.getName());
                    if (checkPurposeOfUse.isPresent()) {
                        updatedPurposesOfUse.add(checkPurposeOfUse.get());
                    }
                }
                if (!updatedPurposesOfUse.isEmpty()) {
                    existingUser.setPurposes(updatedPurposesOfUse);
                }
            }
            // This might need a separate method entirely to deal with, too much to put here
            // at the moment

            // if (userData.getLocation() != null && !userData.getLocation().) {
            // UserLocationData incomingLocation = userData.getLocation();
            // Optional<UserLocationData> checkUserLocationData = userLocationDataRepository
            // .findByName(incomingLocation);
            // if (checkUserLocationData.isPresent()) {
            // existingUser.setLocation(checkUserLocationData.get());
            // }
            // }

            userRepository.save(existingUser);
            System.out.println("User data updated in database for id: " + existingUser.getId());
            UserDTO savedUser = UserMapper.toDTO(existingUser);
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
