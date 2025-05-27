package com.kood.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import com.kood.backend.entity.PurposeOfUse;

public interface PurposeOfUseRepository extends JpaRepository<PurposeOfUse, Long> {

    boolean existsByPurpose(String purpose);

    Optional<PurposeOfUse> findByPurpose(@Param("purpose") String purpose);
}
