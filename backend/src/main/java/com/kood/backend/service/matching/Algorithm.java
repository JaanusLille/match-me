package com.kood.backend.service.matching;

import com.kood.backend.entity.User;
import com.kood.backend.dto.algorithmDTOs.FilterUpdateDTO;
import com.kood.backend.dto.algorithmDTOs.UserMatchDetailDTO;
import com.kood.backend.entity.Interest;
import com.kood.backend.entity.MatchingFilter;
import com.kood.backend.entity.Personality;
import com.kood.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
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
                        case "lookingformen" -> "male".equalsIgnoreCase(candidate.getGender().getName());
                        case "lookingforwomen" -> "female".equalsIgnoreCase(candidate.getGender().getName());
                        case "lookingforother" -> "other".equalsIgnoreCase(candidate.getGender().getName());
                        case "lookingforall" -> true;
                        default -> false; // Invalid preference, exclude by default
                };
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        private boolean ageMatches(Instant birthDate, Integer highestAge, Integer lowestAge) {
                if (birthDate == null)
                        return false;
                LocalDate birthDateLocal = birthDate.atZone(ZoneId.systemDefault()).toLocalDate();
                LocalDate nowLocalDate = Instant.now().atZone(ZoneId.systemDefault()).toLocalDate();
                int age = Period.between(birthDateLocal, nowLocalDate).getYears();

                if (lowestAge != null && age < lowestAge)
                        return false;
                if (highestAge != null && age > highestAge)
                        return false;

                return true;
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        public List<Long> getTopMatchingUsersIDs(
                        User viewer,
                        Integer match_limit,
                        String genderPreference,
                        Integer interestScore,
                        Integer personalityScore,
                        Integer purposeScore,
                        Integer highestAge,
                        Integer lowestAge) {

                return userRepository.findAll().stream()
                                .filter(candidate -> !candidate.getId().equals(viewer.getId()))
                                .filter(candidate -> matchesGenderPreference(candidate, genderPreference))
                                .filter(candidate -> ageMatches(candidate.getBirthDate(), highestAge, lowestAge))

                                .map(candidate -> {
                                        Set<String> viewerInterests = viewer.getInterests().stream()
                                                        .map(Interest::getName)
                                                        .collect(Collectors.toSet());
                                        Set<String> viewerPersonalities = viewer.getPersonalities().stream()
                                                        .map(Personality::getName)

                                                        .collect(Collectors.toSet());

                                        Set<String> candidateInterests = candidate.getInterests().stream()
                                                        .map(Interest::getName)
                                                        .collect(Collectors.toSet());
                                        Set<String> candidatePersonalities = candidate.getPersonalities().stream()
                                                        .map(Personality::getName)
                                                        .collect(Collectors.toSet());

                                        Set<String> sharedInterests = new HashSet<>(viewerInterests);
                                        sharedInterests.retainAll(candidateInterests);

                                        Set<String> sharedPersonalities = new HashSet<>(viewerPersonalities);
                                        sharedPersonalities.retainAll(candidatePersonalities);

                                        int sharedPurposeScore = 0;
                                        if (viewer.getPurpose() != null && candidate.getPurpose() != null
                                                        && viewer.getPurpose().getName().equalsIgnoreCase(
                                                                        candidate.getPurpose().getName())) {
                                                sharedPurposeScore = purposeScore;
                                        }

                                        int score = (sharedInterests.size() * interestScore)
                                                        + (sharedPersonalities.size() * personalityScore)
                                                        + sharedPurposeScore;

                                        return new AbstractMap.SimpleEntry<>(candidate.getId(), score);
                                })
                                .filter(entry -> entry.getValue() >= 0)
                                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                                .limit(match_limit)
                                .map(Map.Entry::getKey)
                                .collect(Collectors.toList());
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        public UserMatchDetailDTO getDetailedMatchInfo(
                        User viewer,
                        User candidate,
                        Integer interestScore,
                        Integer personalityScore,
                        Integer purposeScore) {
                Set<String> viewerInterests = viewer.getInterests().stream()
                                .map(Interest::getName).collect(Collectors.toSet());
                Set<String> viewerPersonalities = viewer.getPersonalities().stream()
                                .map(Personality::getName).collect(Collectors.toSet());

                Set<String> candidateInterests = candidate.getInterests().stream()
                                .map(Interest::getName).collect(Collectors.toSet());
                Set<String> candidatePersonalities = candidate.getPersonalities().stream()
                                .map(Personality::getName).collect(Collectors.toSet());

                Set<String> sharedInterests = new HashSet<>(viewerInterests);
                sharedInterests.retainAll(candidateInterests);

                Set<String> sharedPersonalities = new HashSet<>(viewerPersonalities);
                sharedPersonalities.retainAll(candidatePersonalities);

                int sharedPurposeScore = 0;
                if (viewer.getPurpose() != null && candidate.getPurpose() != null
                                && viewer.getPurpose().getName().equalsIgnoreCase(candidate.getPurpose().getName())) {
                        sharedPurposeScore = purposeScore;
                }

                int score = (sharedInterests.size() * interestScore) +
                                (sharedPersonalities.size() * personalityScore) +
                                sharedPurposeScore;

                LocalDate candidateLocal = candidate.getBirthDate().atZone(ZoneId.systemDefault()).toLocalDate();
                LocalDate nowLocalDate = Instant.now().atZone(ZoneId.systemDefault()).toLocalDate();
                int age = Period.between(candidateLocal, nowLocalDate).getYears();

                return new UserMatchDetailDTO(
                                candidate.getId(),
                                candidate.getUsername(),
                                age,
                                candidate.getGender().getName(),
                                score,
                                sharedInterests.size(),
                                sharedPersonalities.size(),
                                new ArrayList<>(candidateInterests),
                                new ArrayList<>(candidatePersonalities),
                                candidate.getPurpose().getName());
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        public FilterUpdateDTO updateMatchingFilter(User user, FilterUpdateDTO newValues) {
                MatchingFilter filter = user.getMatchingFilter();

                if (filter == null) {
                        filter = new MatchingFilter();
                        user.setMatchingFilter(filter);
                }

                // Time to overwrite the old filter values
                filter.setGenderPreference(newValues.getGenderPreference());
                filter.setInterestScore(newValues.getInterestScore());
                filter.setPersonalityScore(newValues.getPersonalityScore());
                filter.setPurposeScore(newValues.getPurposeScore());
                filter.setHighestAge(newValues.getHighestAge());
                filter.setLowestAge(newValues.getLowestAge());

                userRepository.save(user);

                return newValues;
        }

}
