package com.kood.backend.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kood.backend.dto.UserDTO;
import com.kood.backend.entity.Interest;
import com.kood.backend.repository.InterestRepository;

@Service
public class InterestService {

    private final InterestRepository InterestRepository;

    public InterestService(InterestRepository InterestRepository) {
        this.InterestRepository = InterestRepository;
    }

    public void saveInterestEntity(UserDTO userData) {
        Optional<Interest> existingInterest = InterestRepository.findById(userData.getId()); //
        Interest updatedInterest = existingInterest.get();
        InterestRepository.save(updatedInterest);
    }

}
