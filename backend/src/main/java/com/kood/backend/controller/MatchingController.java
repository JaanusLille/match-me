package com.kood.backend.controller;

import com.kood.backend.dto.algorithmDTOs.AlgorithmPointsDTO;
import com.kood.backend.dto.algorithmDTOs.FilterUpdateDTO;
import com.kood.backend.dto.algorithmDTOs.TestAlgorithmPointsDTO;
import com.kood.backend.dto.algorithmDTOs.UserMatchDetailDTO;
import com.kood.backend.entity.MatchingFilter;
import com.kood.backend.entity.User;
import com.kood.backend.security.jwtconfig.JwtUtils;
import com.kood.backend.service.UserService;
import com.kood.backend.service.matching.Algorithm;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matching")
@CrossOrigin(origins = "http://localhost:5173")

public class MatchingController {

    private final UserService userService;

    public MatchingController(UserService userService) {
        this.userService = userService;
    }

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    Algorithm algorithm;

    // ---------------------------------------------------------------------------------------------------------------------------------------
    // ---------------------------------------------------------------------------------------------------------------------------------------

    @PostMapping("/algorithm_token_objects")
    public ResponseEntity<?> algorithm_token_objects(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody AlgorithmPointsDTO points) {

        User currentUser = userService.getUserByEmail(userDetails);
        List<UserMatchDetailDTO> topProfiles = algorithm.getTopMatchingUsersWithDetails(
                currentUser,
                points.getLimit(),
                points.getGenderPreference(),
                points.getInterestScore(),
                points.getPersonalityScore(),
                points.getPurposeScore(),
                points.getLowestAge(),
                points.getHighestAge());
        return ResponseEntity.ok(topProfiles);
    }

    // ---------------------------------------------------------------------------------------------------------------------------------------
    // ---------------------------------------------------------------------------------------------------------------------------------------

    // This is the endpoint, that the instructions asked for

    // @PostMapping("/recommendations")
    // public ResponseEntity<?> algorithm_token_IDs(
    // @AuthenticationPrincipal UserDetails userDetails,
    // @RequestBody AlgorithmPointsDTO points) {

    // User currentUser = userService.getUserByEmail(userDetails);
    // List<Long> topIds = algorithm.getTopMatchingUsersIDs(
    // currentUser,
    // points.getLimit(),
    // points.getGenderPreference(),
    // points.getInterestScore(),
    // points.getPersonalityScore(),
    // points.getPurposeScore(),
    // points.getLowestAge(),
    // points.getHighestAge());
    // return ResponseEntity.ok(topIds);
    // }

    @PostMapping("/recommendations")
    public ResponseEntity<?> algorithm_token_IDs(
            @AuthenticationPrincipal UserDetails userDetails) {

        User currentUser = userService.getUserByEmail(userDetails);
        MatchingFilter filter = currentUser.getMatchingFilter();

        if (filter == null) {
            return ResponseEntity.badRequest().body("Matching filter not found for this user.");
        }
        List<Long> topIds = algorithm.getTopMatchingUsersIDs(
                currentUser,
                filter.getMatch_limit(),
                filter.getGenderPreference(),
                filter.getInterestScore(),
                filter.getPersonalityScore(),
                filter.getPurposeScore(),
                filter.getHighestAge(),
                filter.getLowestAge());
        return ResponseEntity.ok(topIds);
    }

    // ---------------------------------------------------------------------------------------------------------------------------------------
    // ---------------------------------------------------------------------------------------------------------------------------------------

    @PostMapping("/algorithm_email_objects")
    public ResponseEntity<?> algorithm_email_objects(
            @RequestBody TestAlgorithmPointsDTO points) {

        User currentUser = userService.getUserByOnlyEmailString(points.getEmail());
        List<UserMatchDetailDTO> topProfiles = algorithm.getTopMatchingUsersWithDetails(
                currentUser,
                points.getLimit(),
                points.getGenderPreference(),
                points.getInterestScore(),
                points.getPersonalityScore(),
                points.getPurposeScore(),
                points.getLowestAge(),
                points.getHighestAge());
        return ResponseEntity.ok(topProfiles);
    }

    // ---------------------------------------------------------------------------------------------------------------------------------------
    // ---------------------------------------------------------------------------------------------------------------------------------------

    @PostMapping("/algorithm_email_IDs")
    public ResponseEntity<?> algorithm_email_IDs(
            @RequestBody TestAlgorithmPointsDTO points) {

        User currentUser = userService.getUserByOnlyEmailString(points.getEmail());
        List<Long> topIds = algorithm.getTopMatchingUsersIDs(
                currentUser,
                points.getLimit(),
                points.getGenderPreference(),
                points.getInterestScore(),
                points.getPersonalityScore(),
                points.getPurposeScore(),
                points.getLowestAge(),
                points.getHighestAge());
        return ResponseEntity.ok(topIds);
    }

    // ---------------------------------------------------------------------------------------------------------------------------------------
    // ---------------------------------------------------------------------------------------------------------------------------------------

    @GetMapping("/getMatchInfoByID/{id}")
    public ResponseEntity<UserMatchDetailDTO> getMatchInfoByID(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        User currentUser = userService.getUserByEmail(userDetails);
        User candidate = userService.getRealUserById(id);

        UserMatchDetailDTO matchDetail = algorithm.getDetailedMatchInfo(currentUser, candidate);

        return ResponseEntity.ok(matchDetail);
    }

    // ---------------------------------------------------------------------------------------------------------------------------------------
    // ---------------------------------------------------------------------------------------------------------------------------------------

    @PostMapping("/updateMatchingFilter")
    public ResponseEntity<?> updateDataForFilter(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody FilterUpdateDTO points) {

        User currentUser = userService.getUserByEmail(userDetails);
        FilterUpdateDTO newData = algorithm.updateMatchingFilter(currentUser, points);

        return ResponseEntity.ok(newData);

    }

    // ---------------------------------------------------------------------------------------------------------------------------------------
    // ---------------------------------------------------------------------------------------------------------------------------------------

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kood.backend.dto.EntityDTOs.GenderDTO;
import com.kood.backend.dto.EntityDTOs.InterestDTO;
import com.kood.backend.dto.EntityDTOs.NationalityDTO;
import com.kood.backend.dto.EntityDTOs.PersonalityDTO;
import com.kood.backend.dto.EntityDTOs.PurposeDTO;
import com.kood.backend.dto.LocationDTOs.NamedLocationDTO;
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
    public ResponseEntity<Map<String, Object>> getAllPersonalities(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Set<PersonalityDTO> retrievedPersonalities = personalityService.getAllPersonalities();
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Successfully retrieved all personalities");
        response.put("personalities", retrievedPersonalities);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/getAllInterests")
    public ResponseEntity<Map<String, Object>> getAllInterests(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Set<InterestDTO> retrievedInterests = interestService.getAllInterests();
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Successfully retrieved all interests");
        response.put("interests", retrievedInterests);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/getAllPurposes")
    public ResponseEntity<Map<String, Object>> getAllPurposes(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Set<PurposeDTO> retrievedPurposes = purposeService.getAllPurposes();
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Successfully retrieved all purposes");
        response.put("purposes", retrievedPurposes);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/getAllNationalities")
    public ResponseEntity<Map<String, Object>> getAllNationalities(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Set<NationalityDTO> retrievedNationalities = nationalityService.getAllNationalities();
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Successfully retrieved all nationalities");
        response.put("nationalities", retrievedNationalities);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/getAllGenders")
    public ResponseEntity<Map<String, Object>> getAllGenders(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Set<GenderDTO> retrievedGenders = genderService.getAllGenders();
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Successfully retrieved all genders");
        response.put("genders", retrievedGenders);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/getAllNamedLocations")
    public ResponseEntity<Map<String, Object>> getAllNamedLocations(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Set<NamedLocationDTO> retrievedNamedLocations = namedLocationService.getAllNamedLocations();
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Successfully retrieved all namedLocations");
        response.put("namedLocations", retrievedNamedLocations);
        return ResponseEntity.ok(response);
    }

}
