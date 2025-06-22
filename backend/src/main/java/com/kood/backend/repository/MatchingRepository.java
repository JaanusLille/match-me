package com.kood.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kood.backend.entity.User;

import java.util.Optional;

public interface MatchingRepository extends JpaRepository<User, Long> {
    // Optional<User> findByEmail(String email);

    User findUserByEmail(String email); 

    boolean existsByEmail(String email);

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}