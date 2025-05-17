package com.kood.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kood.backend.entity.PurposeOfUse;

public interface PurposeOfUseRepository extends JpaRepository<PurposeOfUse, Long> {

    boolean existsByPurpose(String purpose);

}
