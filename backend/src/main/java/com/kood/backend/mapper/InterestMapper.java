package com.kood.backend.mapper;

import com.kood.backend.dto.InterestDTO;
import com.kood.backend.entity.Interest;

public class InterestMapper {
    // static because there will be only one of these methods
    public static InterestDTO toDTO(Interest interest) {
        if (interest == null) {
            return null;
        }
        return InterestDTO.builder()
                .id(interest.getId())
                .interest(interest.getInterest())
                .build();
    }

    public static Interest toEntity(InterestDTO interestDTO) {
        if (interestDTO == null) {
            return null;
        }
        Interest interest = new Interest();
        interest.setId(interestDTO.getId());
        interest.setInterest(interestDTO.getInterest());
        return interest;
    }
}
