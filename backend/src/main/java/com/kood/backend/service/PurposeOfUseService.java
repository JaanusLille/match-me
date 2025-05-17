package com.kood.backend.service;

import java.util.Optional;
import org.springframework.stereotype.Service;

import com.kood.backend.dto.PurposeOfUseDTO;
import com.kood.backend.entity.PurposeOfUse;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.exceptions.NotFoundException;
import com.kood.backend.mapper.PurposeOfUseMapper;
import com.kood.backend.repository.PurposeOfUseRepository;

import jakarta.transaction.Transactional;

@Service
public class PurposeOfUseService {

    private final PurposeOfUseRepository purposeOfUseRepository;

    public PurposeOfUseService(PurposeOfUseRepository purposeOfUseRepository) {
        this.purposeOfUseRepository = purposeOfUseRepository;
    }

    // Create
    public void createPurposeOfUse(PurposeOfUseDTO newPurposeOfUse) {
        if (newPurposeOfUse.getPurpose() != null) {
            PurposeOfUse createdPurposeOfUse = new PurposeOfUse();
            createdPurposeOfUse.setPurpose(newPurposeOfUse.getPurpose());
            purposeOfUseRepository.save(createdPurposeOfUse);
        } else {
            throw new NotFoundException("Purpose is null or missing, please add a valid <String> in your request");
        }
    }

    // Retrieve
    public PurposeOfUseDTO getPurposeOfUseById(Long id) {
        Optional<PurposeOfUse> existingPurposeOfUse = purposeOfUseRepository.findById(id);
        if (existingPurposeOfUse.isPresent()) {
            PurposeOfUseDTO foundPurposeOfUseDTO = PurposeOfUseMapper.toDTO(existingPurposeOfUse.get());
            return foundPurposeOfUseDTO;
        }
        throw new BadRequestException("PurposeOfUse with the id: " + id + "not found.");
    }

    // public Set<PurposeOfUse> getAllPurposesOfUse() {
    // }

    // Update

    @Transactional
    public PurposeOfUseDTO updatePurposeOfUse(PurposeOfUseDTO incomingPurposeOfUse) {
        if (incomingPurposeOfUse.getId() != null) {
            Optional<PurposeOfUse> existingPurposeOfUse = purposeOfUseRepository.findById(incomingPurposeOfUse.getId());
            if (existingPurposeOfUse.isPresent()) {
                PurposeOfUse updatedPurpose = existingPurposeOfUse.get();
                updatedPurpose.setPurpose(incomingPurposeOfUse.getPurpose());
                purposeOfUseRepository.save(updatedPurpose);
                return PurposeOfUseMapper.toDTO(updatedPurpose);
            } else {
                createPurposeOfUse(incomingPurposeOfUse);
                return incomingPurposeOfUse;
            }
        } else {
            createPurposeOfUse(incomingPurposeOfUse);
            return incomingPurposeOfUse;
        }
    }

    // Delete
    public void deletePurposeOfUseById(Long id) {
        if (purposeOfUseRepository.existsById(id)) {
            purposeOfUseRepository.deleteById(id);
        } else {
            throw new NotFoundException("No PurposeOfUse found with the id: " + id);
        }
    }
}
