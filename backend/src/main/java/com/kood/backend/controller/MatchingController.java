package com.kood.backend.controller;

import com.kood.backend.dto.LoginDTO;
import com.kood.backend.dto.algorithmDTOs.AlgorithmPointsDTO;
import com.kood.backend.dto.algorithmDTOs.EmailDTO;
import com.kood.backend.dto.algorithmDTOs.TestAlgorithmPointsDTO;
import com.kood.backend.dto.algorithmDTOs.UserMatchDTO;
import com.kood.backend.entity.User;
import com.kood.backend.security.jwtconfig.JwtUtils;
import com.kood.backend.service.AuthService;
import com.kood.backend.service.UserService;
import com.kood.backend.service.matching.Algorithm;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matching")
@CrossOrigin(origins = "http://localhost:3000")

public class MatchingController {

    private final AuthService authService;
    private final UserService userService;

    public MatchingController(AuthService authService, UserService userService) {
        this.authService = authService;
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
    // Endpoint 1

    // Võtab vastu isikuandmed
    // Loob tokeni
    // Leiab tokenist meili
    // Leiab meili abil kasutaja
    // Annab kasutaja edasi Algoritmile
    // Algoritm returnib meile:

    // kasutaja meili,
    // tokeni (sama mis just tekitasime),
    // Andmebaasi kõik kasutajad, koos nende punktisummade, huvide ja
    // isikuomadustega
    // Mida rohkem ühiseid huvisid ja isikuomadusi, seda suurem on punktisumma, seda
    // rohkem eespool/ülevalpool on kasutaja

    @PostMapping("/algorithm")
    public ResponseEntity<?> recommendUsers(@Valid @RequestBody LoginDTO findMatchesRequest) {
        System.err.println(findMatchesRequest);
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            findMatchesRequest.getEmail(),
                            findMatchesRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 1. Generate JWT
            String jwt = jwtUtils.generateJwtToken(authentication);
            // 2. Decode the JWT to get email (this mimics frontend flow)
            String extractedEmail = jwtUtils.getUserNameFromJwtToken(jwt);
            // 3. Load user using extracted email
            User user = authService.findUserByEmail(extractedEmail);

            // 4. Run the matchmaking algorithm

            // List<UserMatchDTO> matches = algorithm.getAllUsersAsMatches();
            // List<UserMatchDTO> matches = algorithm.getAllUsersExcept(user);
            List<UserMatchDTO> matches = algorithm.getMatchesByCommonTraits(user);

            // 5. Return everything
            return ResponseEntity.ok(Map.of(
                    "matches", matches,
                    "token", jwt,
                    "email", extractedEmail));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ---------------------------------------------------------------------------------------------------------------------------------------
    // ---------------------------------------------------------------------------------------------------------------------------------------
    // Endpoint 2

    // See töötab Siiditud kasutajatega
    // Input: Siiditud kasutaja username, email, password
    // Output: email ja Andmebaasi kõik kasutajad, koos nende punktisummade, huvide
    // ja isikuomadustega

    @PostMapping("/algorithmForSeededUsers")
    public ResponseEntity<?> recommendSeededUsers(@Valid @RequestBody LoginDTO findMatchesRequest) {
        System.err.println(findMatchesRequest);
        try {

            User user = authService.findUserByEmail(findMatchesRequest.getEmail());

            List<UserMatchDTO> matches = algorithm.getMatchesByCommonTraits(user);

            return ResponseEntity.ok(Map.of(
                    "matches", matches,
                    "email", findMatchesRequest.getEmail()));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ---------------------------------------------------------------------------------------------------------------------------------------
    // ---------------------------------------------------------------------------------------------------------------------------------------
    // Endpoint 3

    // Kasutab @AuthenticationPrincipal-it
    // s.t. Võtab input-ina sisse vaid tokeni
    // Ja väljutab need 10 kasutaja ID-d, kelle punktisumma on kõrgeim
    // Langevas järjekorras

    // Hetkel kommenteeritud välja, sest "getTopMatchingUserIds" meetod ei tee
    // keerulisemaid arvutusi

    // @PostMapping("/algorithm_Top_10_ID_s_Puhtand")
    // public ResponseEntity<List<Long>> Puhtand_RecommendUsersAndReturn_10_Id_s(
    // @AuthenticationPrincipal UserDetails userDetails) {

    // User currentUser = userService.getUserByEmail(userDetails);
    // List<Long> topIds = algorithm.getTopMatchingUserIds(currentUser, 10);
    // return ResponseEntity.ok(topIds);
    // }

    // ---------------------------------------------------------------------------------------------------------------------------------------
    // ---------------------------------------------------------------------------------------------------------------------------------------
    // Endpoint 4

    // Mõeldud Siidimata kasutajate jaoks
    // Puhtand, (ehk, see on see endpoint, mis peaks tulema lõpplikku tootesse)

    // Input: loo token (kas "/login" endpointis, või "Vikepalu Algorithm" endpointis)
    // Aga "body" peab ikka sisaldama mingit tühja objekti
    // Output: 10 ID-st koosnev long list

    @PostMapping("/algorithm_Top_10_ID_s_Puhtand")
    public ResponseEntity<List<Long>> Puhtand_RecommendUsersAndReturn_10_Id_s(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody AlgorithmPointsDTO points) {

        User currentUser = userService.getUserByEmail(userDetails);
        List<Long> topIds = algorithm.getTopMatchingUserIds_Calculate_Input_Points(currentUser, points.getLimit(),
                points.getInterestScore(), points.getPersonalityScore(), points.getPurposeScore());
        return ResponseEntity.ok(topIds);
    }

    // ---------------------------------------------------------------------------------------------------------------------------------------
    // ---------------------------------------------------------------------------------------------------------------------------------------
    // Endpoint 5

    // Mustand
    // Mõeldud Siiditud kasutajate jaoks
    // Input: email
    // Output: 10 ID-st koosnev long list

    @PostMapping("/algorithm_Top_10_ID_s_Mustand")
    public ResponseEntity<List<Long>> Mustand_RecommendUsersAndReturn_10_Id_s(
            @RequestBody TestAlgorithmPointsDTO points) {

        User currentUser = userService.getUserByOnlyEmailString(points.getEmail());
        List<Long> topIds = algorithm.getTopMatchingUserIds_Calculate_Input_Points(currentUser, points.getLimit(),
                points.getInterestScore(), points.getPersonalityScore(), points.getPurposeScore());
        return ResponseEntity.ok(topIds);
    }

}
