package com.kood.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kood.backend.entity.Location;

public interface LocationRepository extends JpaRepository<Location, Long> {

}
