package com.kood.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kood.backend.entity.Connection;

public interface ConnectionRepository extends JpaRepository<Connection, Long> {

}
