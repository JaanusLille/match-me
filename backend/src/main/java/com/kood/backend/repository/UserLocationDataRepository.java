package com.kood.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kood.backend.entity.LocationData;
import com.kood.backend.entity.User;
import com.kood.backend.entity.UserLocationData;

public interface UserLocationDataRepository extends JpaRepository<UserLocationData, Long> {
    boolean existsByUserAndLocation(User user, LocationData location);

    Optional<UserLocationData> findByUser(User user);
}
