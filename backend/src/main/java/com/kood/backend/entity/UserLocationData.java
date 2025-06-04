package com.kood.backend.entity;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.locationtech.jts.geom.Point;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserLocationData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "geography(Point,4326)")
    private Point point;
    // 4326 — this
    // is the SRID (Spatial Reference System Identifier), specifically:
    // 4326 = WGS 84, the standard used by GPS and browsers.
    // It ensures spatial functions (like distance, proximity, etc.) behave
    // correctly on Earth coordinates.

    private double accuracy;

    LocalDateTime createdAt;

    @ManyToMany(mappedBy = "locations")
    private Set<User> users = new HashSet<>();

    @PrePersist // Runs before persisting(saving) to the database
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

}
