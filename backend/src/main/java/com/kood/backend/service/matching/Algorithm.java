package com.kood.backend.service.matching;

import com.kood.backend.entity.User;
import com.kood.backend.entity.UserLocation;
import com.kood.backend.dto.algorithmDTOs.UserMatchDetailDTO;
import com.kood.backend.dto.algorithmDTOs.UserMatchingFilterDTO;
import com.kood.backend.entity.Interest;
import com.kood.backend.entity.MatchingFilter;
import com.kood.backend.entity.Personality;
import com.kood.backend.repository.UserRepository;
import com.kood.backend.repository.LocationRepository;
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

        private UserRepository userRepository;
        private LocationRepository locationRepository;

        public Algorithm(UserRepository userRepository, LocationRepository locationRepository) {
                this.locationRepository = locationRepository;
                this.userRepository = userRepository;
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        private boolean matchesGenderPreference(User candidate, String genderPreference) {
                if (candidate.getGender() == null) {
                        System.err.println("Skipping candidate with ID " + candidate.getId() + ": gender is null.");
                        return false;                           // Skip the user with null gender
                }

                return switch (genderPreference.toLowerCase()) {
                        case "lookingformen" -> "male".equalsIgnoreCase(candidate.getGender().getName());
                        case "lookingforwomen" -> "female".equalsIgnoreCase(candidate.getGender().getName());
                        case "lookingforother" -> "other".equalsIgnoreCase(candidate.getGender().getName());
                        case "lookingforall" -> true;
                        default -> false;                       // Invalid preference, exclude by default
                };
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        private boolean ageMatches(Instant birthDate, Integer highestAge, Integer lowestAge) {
                if (birthDate == null)
                        return false;
                LocalDate birthDateLocal = birthDate.atZone(ZoneId.systemDefault()).toLocalDate();
                int age = Period.between(birthDateLocal, LocalDate.now()).getYears();

                if (lowestAge != null && age < lowestAge)
                        return false;
                if (highestAge != null && age > highestAge)
                        return false;

                return true;
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        private boolean radiusMatches(User candidate, User viewer, Integer radius) {
                if (radius == null)
                        return true; // No filter applied

                UserLocation viewerLocation = viewer.getLocation();
                UserLocation candidateLocation = candidate.getLocation();

                if (viewerLocation == null || candidateLocation == null)
                        return false;

                Double distanceInMeters = locationRepository
                                .calculateDistanceBetween(viewerLocation.getId(), candidateLocation.getId())
                                .orElse(null);

                if (distanceInMeters == null)
                        return false;

                return (distanceInMeters / 1000.0) <= radius;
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
                        Integer lowestAge,
                        Integer radius) {

                return userRepository.findAll().stream()
                                .filter(candidate -> !candidate.getId().equals(viewer.getId()))
                                .filter(candidate -> matchesGenderPreference(candidate, genderPreference))
                                .filter(candidate -> ageMatches(candidate.getBirthDate(), highestAge, lowestAge))
                                .filter(candidate -> radiusMatches(candidate, viewer, radius))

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

                double distanceA = distanceInMeters / 1000.0;
                double distance = (int) distanceA; // truncate

                int score = (sharedInterests.size() * interestScore) +
                                (sharedPersonalities.size() * personalityScore) +
                                sharedPurposeScore;

                LocalDate candidateLocal = candidate.getBirthDate().atZone(ZoneId.systemDefault()).toLocalDate();
                int age = Period.between(candidateLocal, LocalDate.now()).getYears();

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
                filter.setRadius(points.getRadius());

                userRepository.save(user);

                return points;
        }

        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------

        public List<UserMatchDetailDTO> getTopMatchingUserDetails(
                        User viewer,
                        Integer match_limit,
                        String genderPreference,
                        Integer nationalityScore,
                        Integer interestScore,
                        Integer personalityScore,
                        Integer purposeScore,
                        Integer highestAge,
                        Integer lowestAge,
                        Integer radius) {

                return userRepository.findAll().stream()
                                .filter(candidate -> !candidate.getId().equals(viewer.getId()))
                                .filter(candidate -> matchesGenderPreference(candidate, genderPreference))
                                .filter(candidate -> ageMatches(candidate.getBirthDate(), highestAge, lowestAge))
                                .filter(candidate -> radiusMatches(candidate, viewer, radius))
                                .map(candidate -> {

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
                                        if (viewer.getPurpose() != null && candidate.getPurpose() != null &&
                                                        viewer.getPurpose().getName().equalsIgnoreCase(
                                                                        candidate.getPurpose().getName())) {
                                                sharedPurposeScore = purposeScore;
                                        }

                                        int sharedNationalityScore = 0;
                                        if (viewer.getNationality() != null && candidate.getNationality() != null &&
                                                        viewer.getNationality().getName().equalsIgnoreCase(
                                                                        candidate.getNationality().getName())) {
                                                sharedNationalityScore = nationalityScore;
                                        }

                                        int score = (sharedInterests.size() * interestScore)
                                                        + (sharedPersonalities.size() * personalityScore)
                                                        + sharedPurposeScore + sharedNationalityScore;

                                        double distanceA = locationRepository
                                                        .calculateDistanceBetween(viewer.getLocation().getId(),
                                                                        candidate.getLocation().getId())
                                                        .orElse(0.0) / 1000.0;

                                        double distance = (int) distanceA;

                                        LocalDate candidateLocal = candidate.getBirthDate()
                                                        .atZone(ZoneId.systemDefault()).toLocalDate();

                                        return new UserMatchDetailDTO(
                                                        candidate.getId(),
                                                        candidate.getUsername(),

                                                        Period.between(candidateLocal, LocalDate.now())
                                                                        .getYears(),
                                                        candidate.getGender() != null ? candidate.getGender().getName()
                                                                        : null,
                                                        candidate.getNationality() != null
                                                                        ? candidate.getNationality().getName()
                                                                        : null,
                                                        distance,
                                                        score,
                                                        sharedInterests.size(),
                                                        sharedPersonalities.size(),
                                                        new ArrayList<>(candidateInterests),
                                                        new ArrayList<>(candidatePersonalities),
                                                        candidate.getPurpose() != null
                                                                        ? candidate.getPurpose().getName()
                                                                        : null);
                                })
                                .sorted((a, b) -> Integer.compare(b.getScore(), a.getScore()))
                                .limit(match_limit)
                                .collect(Collectors.toList());
        }
        // ---------------------------------------------------------------------------------------------------------------------------------------
        // ---------------------------------------------------------------------------------------------------------------------------------------
}
