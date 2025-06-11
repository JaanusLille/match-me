package com.kood.backend.controller;

import java.util.Set;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kood.backend.dto.GenderDTO;
import com.kood.backend.dto.InterestDTO;
import com.kood.backend.dto.NationalityDTO;
import com.kood.backend.dto.PersonalityDTO;
import com.kood.backend.dto.PurposeOfUseDTO;
import com.kood.backend.service.GenderService;
import com.kood.backend.service.InterestService;
import com.kood.backend.service.NationalityService;
import com.kood.backend.service.PersonalityService;
import com.kood.backend.service.PurposeOfUseService;

import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api/match")
@CrossOrigin(origins = "http://localhost:5173") // Allow frontend dev server
public class MatchingController {

    private final PersonalityService personalityService;
    private final InterestService interestService;
    private final PurposeOfUseService purposeOfUseService;
    private final NationalityService nationalityService;
    private final GenderService genderService;

    public MatchingController(PersonalityService personalityService, InterestService interestService,
            PurposeOfUseService purposeOfUseService, NationalityService nationalityService,
            GenderService genderService) {
        this.personalityService = personalityService;
        this.interestService = interestService;
        this.purposeOfUseService = purposeOfUseService;
        this.nationalityService = nationalityService;
        this.genderService = genderService;
    }

    @GetMapping("/getAllPersonalities")
    public Set<PersonalityDTO> getAllPersonalities(@AuthenticationPrincipal UserDetails userDetails) {
        Set<PersonalityDTO> retrievedPersonalities = personalityService.getAllPersonalities();
        return retrievedPersonalities;
    }

    @GetMapping("/getAllInterests")
    public Set<InterestDTO> getAllInterests(@AuthenticationPrincipal UserDetails userDetails) {
        Set<InterestDTO> retrievedInterests = interestService.getAllInterests();
        return retrievedInterests;
    }

    @GetMapping("/getAllPurposes")
    public Set<PurposeOfUseDTO> getAllPurposes(@AuthenticationPrincipal UserDetails userDetails) {
        Set<PurposeOfUseDTO> retrievedPurposes = purposeOfUseService.getAllPurposesOfUse();
        return retrievedPurposes;
    }

    @GetMapping("/getAllNationalities")
    public Set<NationalityDTO> getAllNationalities(@AuthenticationPrincipal UserDetails userDetails) {
        Set<NationalityDTO> retrievedNationalities = nationalityService.getAllNationalities();
        return retrievedNationalities;
    }

    @GetMapping("/getAllGenders")
    public Set<GenderDTO> getAllGenders(@AuthenticationPrincipal UserDetails userDetails) {
        Set<GenderDTO> retrievedGenders = genderService.getAllGenders();
        return retrievedGenders;
    }

}
