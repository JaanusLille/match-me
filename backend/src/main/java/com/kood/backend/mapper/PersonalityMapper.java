package com.kood.backend.mapper;

import com.kood.backend.dto.PersonalityDTO;
import com.kood.backend.entity.Personality;

public interface PersonalityMapper {
    // static because there will be only one of these methods
    public static PersonalityDTO toDTO(Personality Personality) {
        if (Personality == null) {
            return null;
        }
        return PersonalityDTO.builder()
                .id(Personality.getId())
                .personality(Personality.getPersonality())
                .build();
    }

    public static Personality toEntity(PersonalityDTO PersonalityDTO) {
        if (PersonalityDTO == null) {
            return null;
        }
        Personality Personality = new Personality();
        Personality.setId(PersonalityDTO.getId());
        Personality.setPersonality(PersonalityDTO.getPersonality());
        return Personality;
    }
}