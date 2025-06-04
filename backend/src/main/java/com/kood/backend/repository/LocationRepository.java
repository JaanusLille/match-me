package com.kood.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kood.backend.entity.UserLocationData;

public interface LocationRepository extends JpaRepository<UserLocationData, Long> {

    @Query(value = "SELECT * FROM user_location WHERE ST_DWithin(point, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326), :threshold)", nativeQuery = true)
    List<UserLocationData> findByNearbyLocation(@Param("lng") double longitude, @Param("lat") double latitude,
            @Param("threshold") double thresholdInMeters);

}
