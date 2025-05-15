package com.kood.backend.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.Personality;
import com.kood.backend.repository.PersonalityRepository;

@Service
public class PersonalityService {

    private final PersonalityRepository personalityRepository;

    public PersonalityService(PersonalityRepository personalityRepository) {
        this.personalityRepository = personalityRepository;
    }

    public void savePersonalityEntity(UserDTO userData) {
        Optional<Personality> existingPersonality = personalityRepository.findById(userData.getId()); //
        Personality updatedPersonality = existingPersonality.get();
        personalityRepository.save(updatedPersonality);
    }

}
