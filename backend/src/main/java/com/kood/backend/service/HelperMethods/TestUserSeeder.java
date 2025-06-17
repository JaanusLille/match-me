package com.kood.backend.service.HelperMethods;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.github.javafaker.Faker;
import com.kood.backend.dto.LocationDTO;
import com.kood.backend.entity.Interest;
// import com.kood.backend.entity.LocationData;
import com.kood.backend.entity.Personality;
import com.kood.backend.entity.PurposeOfUse;
import com.kood.backend.entity.User;
import com.kood.backend.exceptions.DatabaseNotReadyException;
// import com.kood.backend.mapper.LocationMapper;
import com.kood.backend.repository.InterestRepository;
import com.kood.backend.repository.UserRepository;
import com.kood.backend.service.InterestService;
// import com.kood.backend.service.LocationService;
import com.kood.backend.service.PersonalityService;
import com.kood.backend.service.PurposeOfUseService;

@Component
@Profile("dev")
public class TestUserSeeder implements CommandLineRunner {

    private final PurposeOfUseService purposeOfUseService;
    // private final LocationService locationService;
    private final InterestService interestService;
    private final PersonalityService personalityService; // This runs automatically when the app starts, so a 100 new
                                                         // random users on each startup
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private InterestRepository interestRepository;

    private final Random random = new Random();
    private final Faker faker = new Faker();

    TestUserSeeder(PersonalityService personalityService, InterestService interestService,
            // LocationService locationService,
            PurposeOfUseService purposeOfUseService) {
        this.personalityService = personalityService;
        this.interestService = interestService;
        // this.locationService = locationService;
        this.purposeOfUseService = purposeOfUseService;
    }

    @Value("${mockUsers.skip:false}")
    private boolean skipMockUsers;

    @Override
    public void run(String... args) {

        if (skipMockUsers) {
            System.err
                    .println(
                            "--- Skipping Mock User data generation --- This is usually on by default");
            return;
        }

        long existingUserCount = userRepository.count();
        int usersToCreate = 100 - (int) existingUserCount;
        if (usersToCreate <= 0) {
            System.err.println("Database already has at least 100 users, skipping seeding");
            return;
        } else if (usersToCreate > 99) {
            // Check if any interests exist, to prevent errors when creating mock users
            long existingInterestCount = interestRepository.count();
            if (existingInterestCount < 5) {
                throw new DatabaseNotReadyException(
                        "Not enough user entity data available in the database to generate users, please generate all the pertaining fields before starting again or disable mock user generation");
            }
        }

        String defaultImageURL = ("/images/default-profile.png");

        // Generate 100 users with random data with fields varying between lower and
        // upper limits
        for (int i = 0; i < 100; i++) {
            User user = new User();
            user.setUsername(faker.name().username());
            user.setEmail(faker.internet().emailAddress());
            // user.setBirthDate(getRandomBirthDate(LocalDate.now().getYear() - 115, LocalDate.now().getYear() - 18));
            user.setBirthDate(getRandomBirthDate(LocalDate.now().getYear() - 115, LocalDate.now().getYear() - 18));
            user.setGender(getRandomGender());
            user.setPasswordHash("testHashedPassword");
            user.setProfileImageURL(defaultImageURL);
            user.setInterests(getRandomInterests());
            user.setPersonalities(getRandomPersonalities());
            user.setPurposes(getRandomPurposes());

            userRepository.save(user);
            // locationService.createMockUserLocation(getRandomLocation(), user.getEmail());
        }
    }

    public LocalDate getRandomBirthDate(int fromYear, int toYear) {
    // public String getRandomBirthDate(int fromYear, int toYear) {
        // This will be in the exact format the user entity is expected to have
        LocalDate start = LocalDate.of(fromYear, 1, 1); // From Januray 1st of this year
        LocalDate end = LocalDate.of(toYear, 12, 31); // To December 31st of this year

        long startDay = start.toEpochDay(); // Convert to a number before or after January 1st 1970
        long endDay = end.toEpochDay();

        long randomDay = random.nextLong(startDay, endDay + 1); // Random number between these two + 1 to include the
                                                                // last day as well

        LocalDate randomDate = LocalDate.ofEpochDay(randomDay);
        return randomDate;
        // return "25";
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

    public String getRandomGender() {
        String[] genders = { "male", "female", "other" };
        String gender = genders[random.nextInt(genders.length)];
        return gender;
    }

    // public LocationDTO getRandomLocation() {
    //     double randomLatitude = -90 + 180 * random.nextDouble();
    //     double randomLongitude = -180 + 360 * random.nextDouble();
    //     double randomAccuracy = 5 + (95 * random.nextDouble());

    //     LocalDateTime now = LocalDateTime.now();
    //     long randomMinutes = (long) (random.nextDouble() * 30 * 24 * 60);
    //     // Random number of minutes between 0 and 30 days
    //     LocalDateTime randomTimestamp = now.minus(randomMinutes, ChronoUnit.MINUTES);

    //     LocationData randomLocationData = new LocationData();
    //     Coordinate coordinate = new Coordinate(randomLatitude, randomLongitude);
    //     Point randomPoint = new GeometryFactory().createPoint(coordinate);
    //     randomPoint.setSRID(4326);

    //     randomLocationData.setAccuracy(randomAccuracy);
    //     randomLocationData.setPoint(randomPoint);
    //     randomLocationData.setTimestamp(randomTimestamp);
    //     LocationDTO preparedLocation = LocationMapper.toDTO(randomLocationData);
    //     // locationService.createLocation(preparedLocation);
    //     return preparedLocation;
    // }
}
