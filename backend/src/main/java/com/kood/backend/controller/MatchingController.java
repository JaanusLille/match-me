package com.kood.backend.controller;

import java.util.Set;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kood.backend.dto.GenderDTO;
import com.kood.backend.dto.InterestDTO;
import com.kood.backend.dto.NamedLocationDTO;
import com.kood.backend.dto.NationalityDTO;
import com.kood.backend.dto.PersonalityDTO;
import com.kood.backend.dto.PurposeDTO;
import com.kood.backend.security.UserDetailsImpl;
import com.kood.backend.service.GenderService;
import com.kood.backend.service.InterestService;
import com.kood.backend.service.NamedLocationService;
import com.kood.backend.service.NationalityService;
import com.kood.backend.service.PersonalityService;
import com.kood.backend.service.PurposeService;

import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api/match")
public class MatchingController {

    private final PersonalityService personalityService;
    private final InterestService interestService;
    private final PurposeService purposeService;
    private final NationalityService nationalityService;
    private final GenderService genderService;
    private final NamedLocationService namedLocationService;

    public MatchingController(PersonalityService personalityService, InterestService interestService,
            PurposeService purposeService, NationalityService nationalityService,
            GenderService genderService, NamedLocationService namedLocationService) {
        this.personalityService = personalityService;
        this.interestService = interestService;
        this.purposeService = purposeService;
        this.nationalityService = nationalityService;
        this.genderService = genderService;
        this.namedLocationService = namedLocationService;
    }

    @GetMapping("/getAllPersonalities")
    public Set<PersonalityDTO> getAllPersonalities(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Set<PersonalityDTO> retrievedPersonalities = personalityService.getAllPersonalities();
        return retrievedPersonalities;
    }

    @GetMapping("/getAllInterests")
    public Set<InterestDTO> getAllInterests(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Set<InterestDTO> retrievedInterests = interestService.getAllInterests();
        return retrievedInterests;
    }

    @GetMapping("/getAllPurposes")
    public Set<PurposeDTO> getAllPurposes(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Set<PurposeDTO> retrievedPurposes = purposeService.getAllPurposes();
        return retrievedPurposes;
    }

    @GetMapping("/getAllNationalities")
    public Set<NationalityDTO> getAllNationalities(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Set<NationalityDTO> retrievedNationalities = nationalityService.getAllNationalities();
        return retrievedNationalities;
    }

    @GetMapping("/getAllGenders")
    public Set<GenderDTO> getAllGenders(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Set<GenderDTO> retrievedGenders = genderService.getAllGenders();
        return retrievedGenders;
    }

    @GetMapping("/getAllNamedLocations")
    public Set<NamedLocationDTO> getAllNamedLocations(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Set<NamedLocationDTO> retrievedNamedLocations = namedLocationService.getAllNamedLocations();
        return retrievedNamedLocations;
    }

}
