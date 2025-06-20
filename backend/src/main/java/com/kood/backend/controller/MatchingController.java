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

}
