package com.kood.backend.service.matching;

import com.kood.backend.entity.User;
import com.kood.backend.entity.UserLocation;
import com.kood.backend.dto.algorithmDTOs.MatchingFilterDTO;
import com.kood.backend.dto.algorithmDTOs.UserMatchDetailDTO;
import com.kood.backend.dto.algorithmDTOs.UserMatchingFilterDTO;
import com.kood.backend.entity.Interest;
import com.kood.backend.entity.MatchingFilter;
import com.kood.backend.entity.Personality;
import com.kood.backend.repository.UserRepository;
import com.kood.backend.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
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

        private UserRepository userRepository;
        private LocationRepository locationRepository;

        public Algorithm(UserRepository userRepository, LocationRepository locationRepository) {
                this.locationRepository = locationRepository;
                this.userRepository = userRepository;
        }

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

        private boolean ageMatches(LocalDate birthDate, Integer highestAge, Integer lowestAge) {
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

        public List<Long> getTopMatchingUsersIDs(
                        User viewer,
                        Integer match_limit,
                        String genderPreference,
                        Integer nationalityScore,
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

                                        // ----------------- purpose calculations:

                                        int sharedPurposeScore = 0;
                                        if (viewer.getPurpose() != null && candidate.getPurpose() != null
                                                        && viewer.getPurpose().getName().equalsIgnoreCase(
                                                                        candidate.getPurpose().getName())) {
                                                sharedPurposeScore = purposeScore;
                                        }

                                        // -------------- nationality calculations:

                                        int sharedNationalityScore = 0;
                                        if (viewer.getNationality() != null && candidate.getNationality() != null
                                                        && viewer.getNationality().getName().equalsIgnoreCase(
                                                                        candidate.getNationality().getName())) {
                                                sharedNationalityScore = nationalityScore;
                                        }

                                        // ---------------------------------------

                                        int score = (sharedInterests.size() * interestScore)
                                                        + (sharedPersonalities.size() * personalityScore)
                                                        + sharedPurposeScore + sharedNationalityScore;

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
                        UserLocation currentUserLocation,
                        UserLocation candidateLocation,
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

                Double distanceInMeters = locationRepository
                                .calculateDistanceBetween(currentUserLocation.getId(), candidateLocation.getId())
                                .orElse(null);

                double distance = distanceInMeters / 1000.0;

                int score = (sharedInterests.size() * interestScore) +
                                (sharedPersonalities.size() * personalityScore) +
                                sharedPurposeScore;

                int age = Period.between(candidate.getBirthDate(), LocalDate.now()).getYears();

                return new UserMatchDetailDTO(
                                candidate.getId(),
                                candidate.getUsername(),
                                age,
                                candidate.getGender().getName(),
                                candidate.getNationality().getName(),
                                distance,
                                score,
                                sharedInterests.size(),
                                sharedPersonalities.size(),
                                new ArrayList<>(candidateInterests),
                                new ArrayList<>(candidatePersonalities),
                                candidate.getPurpose().getName());
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        public UserMatchingFilterDTO updateMatchingFilter(User user, UserMatchingFilterDTO points) {
                MatchingFilter filter = user.getMatchingFilter();

                if (filter == null) {
                        filter = new MatchingFilter();
                        user.setMatchingFilter(filter);
                }

                // Time to overwrite the old filter values
                filter.setGenderPreference(points.getGenderPreference());
                filter.setNationalityScore(points.getNationalityScore());
                filter.setInterestScore(points.getInterestScore());
                filter.setPersonalityScore(points.getPersonalityScore());
                filter.setPurposeScore(points.getPurposeScore());
                filter.setHighestAge(points.getHighestAge());
                filter.setLowestAge(points.getLowestAge());

                userRepository.save(user);

                return points;
        }

}
