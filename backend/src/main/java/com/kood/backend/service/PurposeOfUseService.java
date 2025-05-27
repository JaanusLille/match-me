package com.kood.backend.service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.kood.backend.dto.PurposeOfUseDTO;
import com.kood.backend.entity.PurposeOfUse;
import com.kood.backend.exceptions.BadRequestException;
import com.kood.backend.exceptions.DuplicateResourceException;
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

            Optional<PurposeOfUse> existingPurpose = purposeOfUseRepository
                    .findByPurpose(createdPurposeOfUse.getPurpose());
            if (existingPurpose.isPresent()) {
                PurposeOfUse existing = existingPurpose.get();
                throw new DuplicateResourceException(
                        "PurposeOfUse " + existing.getPurpose() + "  already exists with the id: " + existing.getId());
            }
            purposeOfUseRepository.save(createdPurposeOfUse);
        } else {
            throw new NotFoundException("Purpose is null or missing, please add a valid <String> in your request");
        }
    }

    public void createPurposeOfUse(Set<PurposeOfUseDTO> newPurposes) {
        if (newPurposes == null || newPurposes.isEmpty()) {
            throw new NotFoundException(
                    "PurposesOfUse input set is null or empty, please provide valid purposesOfUse.");
        }
        for (PurposeOfUseDTO p : newPurposes) {
            createPurposeOfUse(p);
        }
    }

    // Retrieve
    public PurposeOfUseDTO getPurposeOfUseDTOById(Long id) {
        Optional<PurposeOfUse> existingPurposeOfUse = purposeOfUseRepository.findById(id);
        if (existingPurposeOfUse.isPresent()) {
            PurposeOfUseDTO foundPurposeOfUseDTO = PurposeOfUseMapper.toDTO(existingPurposeOfUse.get());
            return foundPurposeOfUseDTO;
        }
        throw new BadRequestException("PurposeOfUse with the id: " + id + "not found.");
    }

    public PurposeOfUse getPurposeOfUseById(Long id) {
        Optional<PurposeOfUse> existingPurposeOfUse = purposeOfUseRepository.findById(id);
        if (existingPurposeOfUse.isPresent()) {
            PurposeOfUse foundPurposeOfUseDTO = existingPurposeOfUse.get();
            return foundPurposeOfUseDTO;
        }
        throw new BadRequestException("PurposeOfUse with the id: " + id + "not found.");
    }

    public Set<PurposeOfUse> getAllPurposesOfUse(Set<PurposeOfUse> incomingPurposesOfUse) {
        Set<PurposeOfUse> retrievedPurposesOfUse = new HashSet<>();
        if (incomingPurposesOfUse != null) {
            for (PurposeOfUse p : incomingPurposesOfUse) {
                PurposeOfUse existingPurposeOfUse = getPurposeOfUseById(p.getId());
                retrievedPurposesOfUse.add(existingPurposeOfUse);
            }
        }
        return retrievedPurposesOfUse;
    }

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
