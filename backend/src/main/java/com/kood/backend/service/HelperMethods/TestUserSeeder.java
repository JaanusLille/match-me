package com.kood.backend.service.HelperMethods;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.github.javafaker.Faker;
import com.kood.backend.entity.Interest;
import com.kood.backend.entity.Personality;
import com.kood.backend.entity.PurposeOfUse;
import com.kood.backend.entity.User;
import com.kood.backend.repository.UserRepository;
import com.kood.backend.service.InterestService;
import com.kood.backend.service.PersonalityService;
import com.kood.backend.service.PurposeOfUseService;

@Component
@Profile("dev")
public class TestUserSeeder implements CommandLineRunner {

    private final PurposeOfUseService purposeOfUseService;

    private final InterestService interestService;

    private final PersonalityService personalityService; // This runs automatically when the app starts, so a 100 new
                                                         // random users on each startup
    @Autowired
    private UserRepository userRepository;

    private final Random random = new Random();
    private final Faker faker = new Faker();

    TestUserSeeder(PersonalityService personalityService, InterestService interestService,
            PurposeOfUseService purposeOfUseService) {
        this.personalityService = personalityService;
        this.interestService = interestService;
        this.purposeOfUseService = purposeOfUseService;
    }

    @Override
    public void run(String... args) {

        long existingUserCount = userRepository.count();
        int usersToCreate = 100 - (int) existingUserCount;
        if (usersToCreate <= 0) {
            System.err.println("Database already has at least 100 users, skipping seeding");
            return;
        }

        String defaultImageURL = ("/images/default-profile.png");
        int minAge = 18;
        int maxAge = 70;
        // Generate 100 users with random data with fields varying between lower and
        // upper limits
        for (int i = 0; i < 100; i++) {
            User user = new User();
            int age = random.nextInt(maxAge - minAge + 1) + minAge;
            user.setUsername(faker.name().username());
            user.setEmail(faker.internet().emailAddress());
            user.setAge(age);
            user.setPasswordHash("testHashedPassword");
            user.setProfileImageURL(defaultImageURL);
            user.setInterests(getRandomInterests());
            user.setPersonalities(getRandomPersonalities());
            user.setPurposes(getRandomPurposes());

            userRepository.save(user);
        }
    }

    public Set<Long> pickMultipleRandom(Long minID, Long maxID, int count) {

        Set<Long> randomIDSet = new HashSet<>();
        while (randomIDSet.size() < count) {
            Long randomNumber = random.nextLong(maxID - minID + 1) + minID;
            randomIDSet.add(randomNumber);
        }
        return randomIDSet;
    }

    public int getRandomCount(int minCount, int maxCount) {
        return random.nextInt(maxCount - minCount + 1) + minCount;
    }

    public Set<Interest> getRandomInterests() {
        int randomInterestCount = getRandomCount(2, 5);
        Long minInterests = (long) 1;
        Long maxInterests = (long) 19;
        Set<Long> randomSetIntegers = pickMultipleRandom(minInterests, maxInterests, randomInterestCount);

        Set<Interest> aSetOfRandomInterests = new HashSet<>();
        for (Long randomID : randomSetIntegers) {
            Interest newInterest = interestService.getInterestById(randomID);
            if (newInterest != null) {
                aSetOfRandomInterests.add(newInterest);
            }
        }
        return aSetOfRandomInterests;
    }

    public Set<Personality> getRandomPersonalities() {
        int randomPersonalityCount = getRandomCount(2, 5);
        Long minPersonalities = (long) 2;
        Long maxPersonalities = (long) 32;
        Set<Long> randomSetIntegers = pickMultipleRandom(minPersonalities, maxPersonalities, randomPersonalityCount);

        Set<Personality> aSetOfRandomPersonalities = new HashSet<>();
        for (Long randomID : randomSetIntegers) {
            Personality newPersonality = personalityService.getPersonalityById(randomID);
            if (newPersonality != null) {
                aSetOfRandomPersonalities.add(newPersonality);
            }
        }
        return aSetOfRandomPersonalities;
    }

    public Set<PurposeOfUse> getRandomPurposes() {
        int randomPurposeCount = getRandomCount(1, 1);
        Long minPurposes = (long) 1;
        Long maxPurposes = (long) 5;
        Set<Long> randomSetIntegers = pickMultipleRandom(minPurposes, maxPurposes, randomPurposeCount);

        Set<PurposeOfUse> aSetOfRandomPurposes = new HashSet<>();
        for (Long randomID : randomSetIntegers) {
            PurposeOfUse newPurpose = purposeOfUseService.getPurposeOfUseById(randomID);
            if (newPurpose != null) {
                aSetOfRandomPurposes.add(newPurpose);
            }
        }
        return aSetOfRandomPurposes;
    }

}
