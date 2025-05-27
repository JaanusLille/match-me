package com.kood.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import com.kood.backend.entity.Personality;

public interface PersonalityRepository extends JpaRepository<Personality, Long> {
    Optional<Personality> findByPersonality(@Param("personality") String personality);
}
