package com.kood.backend.dto.algorithmDTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

import com.kood.backend.entity.Gender;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserMatchDetailDTO {
    private Long id;
    private String username;
    private int age;
    private Gender gender;
    private int score;
    private int sharedInterests;
    private int sharedPersonalities;
    private List<String> interests;
    private List<String> personalities;
    private String purpose;
}
