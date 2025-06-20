package com.kood.backend.service.matching;

import com.kood.backend.entity.User;
import com.kood.backend.dto.algorithmDTOs.FilterUpdateDTO;
import com.kood.backend.dto.algorithmDTOs.UserMatchDetailDTO;
import com.kood.backend.entity.Interest;
import com.kood.backend.entity.MatchingFilter;
import com.kood.backend.entity.Personality;
import com.kood.backend.entity.PurposeOfUse;
import com.kood.backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class Algorithm {

        @Autowired
        private UserRepository userRepository;

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        private boolean matchesGenderPreference(User candidate, String genderPreference) {
                return switch (genderPreference.toLowerCase()) {
                        case "lookingformen" -> "male".equalsIgnoreCase(candidate.getGender());
                        case "lookingforwomen" -> "female".equalsIgnoreCase(candidate.getGender());
                        case "lookingforother" -> "other".equalsIgnoreCase(candidate.getGender());
                        case "lookingforall" -> true;
                        default -> false; // Invalid preference, exclude by default
                };
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        private boolean ageMatches(LocalDate birthDate, Integer lowestAge, Integer highestAge) {
                if (birthDate == null)
                        return false;

                int age = Period.between(birthDate, LocalDate.now()).getYears();

                if (lowestAge != null && age < lowestAge)
                        return false;
                if (highestAge != null && age > highestAge)
                        return false;

                return true;
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        public List<UserMatchDetailDTO> getTopMatchingUsersWithDetails(
                        User viewer,
                        int limit,
                        String genderPreference,
                        int interestScore,
                        int personalityScore,
                        int purposeScore,
                        Integer lowestAge,
                        Integer highestAge) {

                return userRepository.findAll().stream()
                                .filter(candidate -> !candidate.getId().equals(viewer.getId()))
                                .filter(candidate -> matchesGenderPreference(candidate, genderPreference))
                                .filter(candidate -> ageMatches(candidate.getBirthDate(), lowestAge, highestAge))

                                .map(candidate -> {
                                        // Extract trait names
                                        Set<String> viewerInterests = viewer.getInterests().stream()
                                                        .map(Interest::getName)
                                                        .collect(Collectors.toSet());
                                        Set<String> viewerPersonalities = viewer.getPersonalities().stream()
                                                        .map(Personality::getName)
                                                        .collect(Collectors.toSet());
                                        Set<String> viewerPurposes = viewer.getPurposes().stream()
                                                        .map(PurposeOfUse::getName)
                                                        .collect(Collectors.toSet());

                                        Set<String> candidateInterests = candidate.getInterests().stream()
                                                        .map(Interest::getName)
                                                        .collect(Collectors.toSet());
                                        Set<String> candidatePersonalities = candidate.getPersonalities().stream()
                                                        .map(Personality::getName)
                                                        .collect(Collectors.toSet());
                                        Set<String> candidatePurposes = candidate.getPurposes().stream()
                                                        .map(PurposeOfUse::getName)
                                                        .collect(Collectors.toSet());

                                        // Clone and retain to get intersection counts
                                        Set<String> sharedInterests = new HashSet<>(viewerInterests);
                                        sharedInterests.retainAll(candidateInterests);

                                        Set<String> sharedPersonalities = new HashSet<>(viewerPersonalities);
                                        sharedPersonalities.retainAll(candidatePersonalities);

                                        Set<String> sharedPurposes = new HashSet<>(viewerPurposes);
                                        sharedPurposes.retainAll(candidatePurposes);

                                        int score = (sharedInterests.size() * interestScore)
                                                        + (sharedPersonalities.size() * personalityScore)
                                                        + (sharedPurposes.size() * purposeScore);

                                        return new AbstractMap.SimpleEntry<>(candidate, new Object[] {
                                                        score,
                                                        sharedInterests.size(),
                                                        sharedPersonalities.size()
                                        });
                                })
                                .filter(entry -> (int) entry.getValue()[0] >= 0)
                                .sorted((a, b) -> Integer.compare((int) b.getValue()[0], (int) a.getValue()[0]))
                                .limit(limit)
                                .map(entry -> {
                                        User user = entry.getKey();
                                        int score = (int) entry.getValue()[0];
                                        int sharedInterests = (int) entry.getValue()[1];
                                        int sharedPersonalities = (int) entry.getValue()[2];
                                        int age = Period.between(user.getBirthDate(), LocalDate.now()).getYears();

                                        List<String> interests = user.getInterests().stream()
                                                        .map(Interest::getName)
                                                        .collect(Collectors.toList());

                                        List<String> personalities = user.getPersonalities().stream()
                                                        .map(Personality::getName)
                                                        .collect(Collectors.toList());

                                        List<String> purposes = user.getPurposes().stream()
                                                        .map(PurposeOfUse::getName)
                                                        .collect(Collectors.toList());

                                        return new UserMatchDetailDTO(
                                                        user.getId(),
                                                        user.getUsername(),
                                                        age,
                                                        user.getGender(),
                                                        score,
                                                        sharedInterests,
                                                        sharedPersonalities,
                                                        interests,
                                                        personalities,
                                                        purposes);
                                })
                                .collect(Collectors.toList());
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        public List<Long> getTopMatchingUsersIDs(
                        User viewer,
                        int limit,
                        String genderPreference,
                        int interestScore,
                        int personalityScore,
                        int purposeScore,
                        Integer lowestAge,
                        Integer highestAge) {

                return userRepository.findAll().stream()
                                .filter(candidate -> !candidate.getId().equals(viewer.getId()))
                                .filter(candidate -> matchesGenderPreference(candidate, genderPreference))
                                .filter(candidate -> ageMatches(candidate.getBirthDate(), lowestAge, highestAge))

                                .map(candidate -> {
                                        Set<String> viewerInterests = viewer.getInterests().stream()
                                                        .map(Interest::getName)
                                                        .collect(Collectors.toSet());
                                        Set<String> viewerPersonalities = viewer.getPersonalities().stream()
                                                        .map(Personality::getName)
                                                        .collect(Collectors.toSet());
                                        Set<String> viewerPurposes = viewer.getPurposes().stream()
                                                        .map(PurposeOfUse::getName)
                                                        .collect(Collectors.toSet());

                                        Set<String> candidateInterests = candidate.getInterests().stream()
                                                        .map(Interest::getName)
                                                        .collect(Collectors.toSet());
                                        Set<String> candidatePersonalities = candidate.getPersonalities().stream()
                                                        .map(Personality::getName)
                                                        .collect(Collectors.toSet());
                                        Set<String> candidatePurposes = candidate.getPurposes().stream()
                                                        .map(PurposeOfUse::getName)
                                                        .collect(Collectors.toSet());

                                        Set<String> sharedInterests = new HashSet<>(viewerInterests);
                                        sharedInterests.retainAll(candidateInterests);

                                        Set<String> sharedPersonalities = new HashSet<>(viewerPersonalities);
                                        sharedPersonalities.retainAll(candidatePersonalities);

                                        Set<String> sharedPurposes = new HashSet<>(viewerPurposes);
                                        sharedPurposes.retainAll(candidatePurposes);

                                        int score = (sharedInterests.size() * interestScore)
                                                        + (sharedPersonalities.size() * personalityScore)
                                                        + (sharedPurposes.size() * purposeScore);

                                        return new AbstractMap.SimpleEntry<>(candidate.getId(), score);
                                })
                                .filter(entry -> entry.getValue() >= 0)
                                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                                .limit(limit)
                                .map(Map.Entry::getKey)
                                .collect(Collectors.toList());
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        public UserMatchDetailDTO getDetailedMatchInfo(User viewer, User candidate) {
                Set<String> viewerInterests = viewer.getInterests().stream()
                                .map(Interest::getName).collect(Collectors.toSet());
                Set<String> viewerPersonalities = viewer.getPersonalities().stream()
                                .map(Personality::getName).collect(Collectors.toSet());
                Set<String> viewerPurposes = viewer.getPurposes().stream()
                                .map(PurposeOfUse::getName).collect(Collectors.toSet());

                Set<String> candidateInterests = candidate.getInterests().stream()
                                .map(Interest::getName).collect(Collectors.toSet());
                Set<String> candidatePersonalities = candidate.getPersonalities().stream()
                                .map(Personality::getName).collect(Collectors.toSet());
                Set<String> candidatePurposes = candidate.getPurposes().stream()
                                .map(PurposeOfUse::getName).collect(Collectors.toSet());

                Set<String> sharedInterests = new HashSet<>(viewerInterests);
                sharedInterests.retainAll(candidateInterests);

                Set<String> sharedPersonalities = new HashSet<>(viewerPersonalities);
                sharedPersonalities.retainAll(candidatePersonalities);

                Set<String> sharedPurposes = new HashSet<>(viewerPurposes);
                sharedPurposes.retainAll(candidatePurposes);

                int score = sharedInterests.size() + sharedPersonalities.size() + sharedPurposes.size();

                int age = Period.between(candidate.getBirthDate(), LocalDate.now()).getYears();

                return new UserMatchDetailDTO(
                                candidate.getId(),
                                candidate.getUsername(),
                                age,
                                candidate.getGender(),
                                score,
                                sharedInterests.size(),
                                sharedPersonalities.size(),
                                new ArrayList<>(candidateInterests),
                                new ArrayList<>(candidatePersonalities),
                                new ArrayList<>(candidatePurposes));
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        public FilterUpdateDTO updateMatchingFilter(User user, FilterUpdateDTO newValues) {
                MatchingFilter filter = user.getMatchingFilter();

                if (filter == null) {
                        filter = new MatchingFilter();
                        user.setMatchingFilter(filter);
                }

                // we overwrite the old filter values
                filter.setGenderPreference(newValues.getGenderPreference());
                filter.setInterestScore(newValues.getInterestScore());
                filter.setPersonalityScore(newValues.getPersonalityScore());
                filter.setPurposeScore(newValues.getPurposeScore());
                filter.setLowestAge(newValues.getLowestAge());
                filter.setHighestAge(newValues.getHighestAge());

                userRepository.save(user); 

                return newValues;
        }

}
