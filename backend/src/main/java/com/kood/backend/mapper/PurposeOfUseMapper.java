package com.kood.backend.mapper;

import com.kood.backend.dto.PurposeOfUseDTO;
import com.kood.backend.entity.PurposeOfUse;

public interface PurposeOfUseMapper {
    // static because there will be only one of these methods
    public static PurposeOfUseDTO toDTO(PurposeOfUse PurposeOfUse) {
        if (PurposeOfUse == null) {
            return null;
        }
        return PurposeOfUseDTO.builder()
                .id(PurposeOfUse.getId())
                .name(PurposeOfUse.getName())
                .build();
    }

    public static PurposeOfUse toEntity(PurposeOfUseDTO PurposeOfUseDTO) {
        if (PurposeOfUseDTO == null) {
            return null;
        }
        PurposeOfUse PurposeOfUse = new PurposeOfUse();
        PurposeOfUse.setId(PurposeOfUseDTO.getId());
        PurposeOfUse.setName(PurposeOfUseDTO.getName());
        return PurposeOfUse;
    }
}