package com.kood.backend.service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.kood.backend.dto.PersonalityDTO;
import com.kood.backend.entity.Personality;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.exceptions.DuplicateResourceException;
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

            Optional<Personality> existingPersonality = personalityRepository
                    .findByPersonality(createdPersonality.getPersonality());
            if (existingPersonality.isPresent()) {
                Personality existing = existingPersonality.get();
                throw new DuplicateResourceException("Personality" + existing.getPersonality()
                        + "  already exists with the id: " + existing.getId());
            }
            personalityRepository.save(createdPersonality);
        } else {
            throw new NotFoundException("Personality is null or missing, please add a valid <String> in your request");
        }
    }

    public void createPersonality(Set<PersonalityDTO> newPersonalities) {
        if (newPersonalities == null || newPersonalities.isEmpty()) {
            throw new NotFoundException(
                    "Personalities input set is null or empty, please provide valid personalities.");
        }
        for (PersonalityDTO p : newPersonalities) {
            createPersonality(p);
        }
    }

    // Retrieve
    public PersonalityDTO getPersonalityDTOById(Long id) {
        Optional<Personality> existingPersonality = personalityRepository.findById(id);
        if (existingPersonality.isPresent()) {
            PersonalityDTO foundPersonalityDTO = PersonalityMapper.toDTO(existingPersonality.get());
            return foundPersonalityDTO;
        }
        throw new BadRequestException("Personality with the id: " + id + "not found.");
    }

    public Personality getPersonalityById(Long id) {
        Optional<Personality> existingPersonality = personalityRepository.findById(id);
        if (existingPersonality.isPresent()) {
            Personality p = existingPersonality.get();
            return p;
        }
        throw new BadRequestException("Personality with the id: " + id + "not found.");
    }

    public Set<Personality> getAllPersonalities(Set<Personality> incomingPersonalities) {
        Set<Personality> retrievedPersonalities = new HashSet<>();
        if (incomingPersonalities != null) {
            for (Personality p : incomingPersonalities) {
                Personality existingPersonality = getPersonalityById(p.getId());
                retrievedPersonalities.add(existingPersonality);
            }
        }
        return retrievedPersonalities;
    }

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
