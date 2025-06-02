package com.kood.backend.entity;

import java.util.HashSet;
import java.util.Set;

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
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String location; // this is just a placeholder, it will change depending on what format geodata
                             // needs

    String createdAt;

    @ManyToMany(mappedBy = "location")
    private Set<User> users = new HashSet<>();

}
