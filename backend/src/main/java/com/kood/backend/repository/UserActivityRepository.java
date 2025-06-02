package com.kood.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kood.backend.entity.UserActivity;

public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {

}
