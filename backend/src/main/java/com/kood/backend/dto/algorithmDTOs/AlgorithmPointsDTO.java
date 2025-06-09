package com.kood.backend.dto.algorithmDTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor

public class AlgorithmPointsDTO {
    private int limit;
    private String genderPreference;
    private int interestScore;
    private int personalityScore;
    private int purposeScore;
    private Integer lowestAge;
    private Integer highestAge;
}

