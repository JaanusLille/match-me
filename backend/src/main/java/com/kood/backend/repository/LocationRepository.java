// package com.kood.backend.repository;

// import java.util.Optional;

// import org.springframework.data.jpa.repository.JpaRepository;
// import org.springframework.data.jpa.repository.Query;
// import org.springframework.data.repository.query.Param;

// import com.kood.backend.entity.LocationData;

// public interface LocationRepository extends JpaRepository<LocationData, Long> {

//     @Query(value = """
//             SELECT * FROM location_data
//             WHERE ST_DWithin(
//                 geography(point),
//                 geography(ST_MakePoint(:longitude, :latitude)),
//                 :thresholdMeters
//             )
//             LIMIT 1
//             """, nativeQuery = true)
//     Optional<LocationData> findExistingLocation( // -----------
//             @Param("longitude") double longitude,
//             @Param("latitude") double latitude,
//             @Param("thresholdMeters") double thresholdMeters);

// }
