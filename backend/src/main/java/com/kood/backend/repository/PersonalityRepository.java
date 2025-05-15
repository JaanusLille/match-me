package com.kood.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kood.backend.entity.Personality;

public interface PersonalityRepository extends JpaRepository<Personality, Long> {

}
