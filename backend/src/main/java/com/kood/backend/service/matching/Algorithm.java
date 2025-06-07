package com.kood.backend.service.matching;

import com.kood.backend.entity.User;
import com.kood.backend.dto.algorithmDTOs.UserMatchDTO;
import com.kood.backend.entity.Interest;
import com.kood.backend.entity.Personality;
import com.kood.backend.entity.PurposeOfUse;
import com.kood.backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.AbstractMap;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class Algorithm {

        @Autowired
        private UserRepository userRepository;

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------
        // See returnib kõik kasutajad ja nende huvid ja isiksused
        // Peab üle testima
        // Sest äkki see ei tööta peale sugude ja sünnipäevade lisamist

        // public List<UserMatchDTO> getAllUsersAsMatches() {
        // return userRepository.findAll().stream()
        // .map(user -> new UserMatchDTO(
        // user.getUsername(),
        // 0, // score placeholder
        // user.getInterests().stream()
        // .map(Interest::getName)
        // .collect(Collectors.toList()),
        // user.getPersonalities().stream()
        // .map(Personality::getName)
        // .collect(Collectors.toList())))
        // .collect(Collectors.toList());
        // }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------
        // Nagu eelmine, aga seekord ei returnita kasutajat, kes on sisse loginud

        // public List<UserMatchDTO> getAllUsersExcept(User currentUser) {
        // return userRepository.findAll().stream()
        // .filter(user -> !user.getId().equals(currentUser.getId()))
        // .map(user -> new UserMatchDTO(
        // user.getUsername(),
        // 0, // placeholder score
        // user.getInterests().stream()
        // .map(interest -> interest.getName())
        // .collect(Collectors.toList()),
        // user.getPersonalities().stream()
        // .map(personality -> personality.getName())
        // .collect(Collectors.toList())))
        // .collect(Collectors.toList());
        // }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------
        // Arvutusmeetod
        // See arvutab välja kahe kasutaja ühiste huvide ja isikuomaduste punktisumma
        // Return-iva meetodi abimeetod

        private int calculateTraitOverlapScore(User userA, User userB) {
                Set<String> aInterests = userA.getInterests().stream()
                                .map(interest -> interest.getName())
                                .collect(Collectors.toSet());

                Set<String> bInterests = userB.getInterests().stream()
                                .map(interest -> interest.getName())
                                .collect(Collectors.toSet());

                Set<String> aPersonalities = userA.getPersonalities().stream()
                                .map(p -> p.getName())
                                .collect(Collectors.toSet());

                Set<String> bPersonalities = userB.getPersonalities().stream()
                                .map(p -> p.getName())
                                .collect(Collectors.toSet());

                // count common interests
                aInterests.retainAll(bInterests);
                aPersonalities.retainAll(bPersonalities);

                return aInterests.size() + aPersonalities.size();
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        public List<UserMatchDTO> getMatchesByCommonTraits(User currentUser) {
                return userRepository.findAll().stream()
                                .filter(user -> !user.getId().equals(currentUser.getId())) // Exclude self
                                .map(candidate -> {
                                        int score = calculateTraitOverlapScore(currentUser, candidate);

                                        List<String> interests = candidate.getInterests().stream()
                                                        .map(interest -> interest.getName())
                                                        .collect(Collectors.toList());

                                        List<String> personalities = candidate.getPersonalities().stream()
                                                        .map(p -> p.getName())
                                                        .collect(Collectors.toList());

                                        return new UserMatchDTO(
                                                        candidate.getUsername(),
                                                        score,
                                                        interests,
                                                        personalities);
                                })
                                .sorted(Comparator.comparingInt(UserMatchDTO::getScore).reversed()) // ,sort by score
                                                                                                    // descending
                                .collect(Collectors.toList());
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        public List<Long> getTopMatchingUserIds_Calculate_Input_Points(
                        User viewer,
                        int limit,
                        int interestScore,
                        int personalityScore,
                        int purposeScore) {

                return userRepository.findAll().stream()
                                .filter(candidate -> !candidate.getId().equals(viewer.getId()))
                                .map(candidate -> new AbstractMap.SimpleEntry<>(
                                                candidate,
                                                calculateCustomOverlapScore(viewer, candidate, interestScore,
                                                                personalityScore, purposeScore)))
                                .filter(entry -> entry.getValue() >= 0)
                                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue())) // decsending score
                                .limit(limit)
                                .map(entry -> entry.getKey().getId())
                                .collect(Collectors.toList());
        }

        private int calculateCustomOverlapScore(User userA, User userB,
                        int interestScore,
                        int personalityScore,
                        int purposeScore) {

                Set<String> aInterests = userA.getInterests().stream()
                                .map(Interest::getName)
                                .collect(Collectors.toSet());

                Set<String> bInterests = userB.getInterests().stream()
                                .map(Interest::getName)
                                .collect(Collectors.toSet());

                Set<String> aPersonalities = userA.getPersonalities().stream()
                                .map(Personality::getName)
                                .collect(Collectors.toSet());

                Set<String> bPersonalities = userB.getPersonalities().stream()
                                .map(Personality::getName)
                                .collect(Collectors.toSet());

                Set<String> aPurposes = userA.getPurposes().stream()
                                .map(PurposeOfUse::getName)
                                .collect(Collectors.toSet());

                Set<String> bPurposes = userB.getPurposes().stream()
                                .map(PurposeOfUse::getName)
                                .collect(Collectors.toSet());

                // calculate overlapp
                aInterests.retainAll(bInterests);
                aPersonalities.retainAll(bPersonalities);
                aPurposes.retainAll(bPurposes);

                return (aInterests.size() * interestScore)
                                + (aPersonalities.size() * personalityScore)
                                + (aPurposes.size() * purposeScore);
        }

}
