package com.kood.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kood.backend.entity.UserEntities.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    User findUserByEmail(String email); // This is used only by the algorithm

    boolean existsByEmail(String email);

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}