package com.kood.backend.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kood.backend.dto.PersonalityDTO;
import com.kood.backend.entity.Personality;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.exceptions.NotFoundException;
import com.kood.backend.mapper.PersonalityMapper;
import com.kood.backend.repository.PersonalityRepository;
import jakarta.transaction.Transactional;

@Service
public class PersonalityService {

    private final PersonalityRepository personalityRepository;

    public PersonalityService(PersonalityRepository personalityRepository) {
        this.personalityRepository = personalityRepository;
    }

    // Create
    public void createPersonality(PersonalityDTO newPersonality) {
        if (newPersonality.getPersonality() != null) {
            Personality createdPersonality = new Personality();
            createdPersonality.setPersonality(newPersonality.getPersonality());
            personalityRepository.save(createdPersonality);
        } else {
            throw new NotFoundException("Personality is null or missing, please add a valid <String> in your request");
        }
    }

    // Retrieve
    public PersonalityDTO getPersonalityById(Long id) {
        Optional<Personality> existingPersonality = personalityRepository.findById(id);
        if (existingPersonality.isPresent()) {
            PersonalityDTO foundPersonalityDTO = PersonalityMapper.toDTO(existingPersonality.get());
            return foundPersonalityDTO;
        }
        throw new BadRequestException("Personality with the id: " + id + "not found.");
    }

    // public Set<Personality> getAllPersonalitysOfUse() {
    // }

    // Update

    @Transactional
    public PersonalityDTO updatePersonality(PersonalityDTO incomingPersonality) {
        if (incomingPersonality.getId() != null) {
            Optional<Personality> existingPersonality = personalityRepository.findById(incomingPersonality.getId());
            if (existingPersonality.isPresent()) {
                Personality updatedPersonality = existingPersonality.get();
                updatedPersonality.setPersonality(incomingPersonality.getPersonality());
                personalityRepository.save(updatedPersonality);
                return PersonalityMapper.toDTO(updatedPersonality);
            } else {
                createPersonality(incomingPersonality);
                return incomingPersonality;
            }
        } else {
            createPersonality(incomingPersonality);
            return incomingPersonality;
        }
    }

    // Delete
    public void deletePersonalityById(Long id) {
        if (personalityRepository.existsById(id)) {
            personalityRepository.deleteById(id);
        } else {
            throw new NotFoundException("No Personality found with the id: " + id);
        }
    }

}
