package com.kood.backend.service;

import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;
import com.kood.backend.entity.PurposeOfUse;
import com.kood.backend.repository.PurposeOfUseRepository;

@Service
public class PurposeOfUseService {

    private final PurposeOfUseRepository purposeOfUseRepository;

    public PurposeOfUseService(PurposeOfUseRepository purposeOfUseRepository) {
        this.purposeOfUseRepository = purposeOfUseRepository;
    }

    public void savePurposeOfUseEntity(PurposeOfUse incomingPurposeOfUse) {
        Optional<PurposeOfUse> existingPurposeOfUse = purposeOfUseRepository.findById(incomingPurposeOfUse.getId()); //
        if (existingPurposeOfUse.isPresent()) {
            PurposeOfUse updatedPurpose = existingPurposeOfUse.get();
            purposeOfUseRepository.save(updatedPurpose);
        } else {
            PurposeOfUse newPurpose = new PurposeOfUse();
            newPurpose = incomingPurposeOfUse;
            purposeOfUseRepository.save(newPurpose);
        }
        // This is for a single purpose, need to make a separate method to loop this
        // same method through the set to check every entry and either retrieve or
        // create the new instance
    }

    public void savePurposeOfUseEntities(Set<PurposeOfUse> incomingPurposeOfUses) {
        if (incomingPurposeOfUses.size() > 0) {
            for (PurposeOfUse purpose : incomingPurposeOfUses) {
                savePurposeOfUseEntity(purpose);
            }
        }
    }

}
