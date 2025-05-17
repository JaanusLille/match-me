package com.kood.backend.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kood.backend.dto.InterestDTO;
import com.kood.backend.entity.Interest;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.exceptions.NotFoundException;
import com.kood.backend.mapper.InterestMapper;
import com.kood.backend.repository.InterestRepository;
import jakarta.transaction.Transactional;

@Service
public class InterestService {

    private final InterestRepository InterestRepository;

    public InterestService(InterestRepository InterestRepository) {
        this.InterestRepository = InterestRepository;
    }

    // Create
    public void createInterest(InterestDTO newInterest) {
        if (newInterest.getInterest() != null) {
            Interest createdInterest = new Interest();
            createdInterest.setInterest(newInterest.getInterest());
            InterestRepository.save(createdInterest);
        } else {
            throw new NotFoundException("Interest is null or missing, please add a valid <String> in your request");
        }
    }

    // Retrieve
    public InterestDTO getInterestById(Long id) {
        Optional<Interest> existingInterest = InterestRepository.findById(id);
        if (existingInterest.isPresent()) {
            InterestDTO foundInterestDTO = InterestMapper.toDTO(existingInterest.get());
            return foundInterestDTO;
        }
        throw new BadRequestException("Interest with the id: " + id + "not found.");
    }

    // public Set<Interest> getAllInterestsOfUse() {
    // }

    // Update

    @Transactional
    public InterestDTO updateInterest(InterestDTO incomingInterest) {
        if (incomingInterest.getId() != null) {
            Optional<Interest> existingInterest = InterestRepository.findById(incomingInterest.getId());
            if (existingInterest.isPresent()) {
                Interest updatedInterest = existingInterest.get();
                updatedInterest.setInterest(incomingInterest.getInterest());
                InterestRepository.save(updatedInterest);
                return InterestMapper.toDTO(updatedInterest);
            } else {
                createInterest(incomingInterest);
                return incomingInterest;
            }
        } else {
            createInterest(incomingInterest);
            return incomingInterest;
        }
    }

    // Delete
    public void deleteInterestById(Long id) {
        if (InterestRepository.existsById(id)) {
            InterestRepository.deleteById(id);
        } else {
            throw new NotFoundException("No Interest found with the id: " + id);
        }
    }

}
