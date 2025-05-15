package com.kood.backend.entity;

import java.time.LocalDateTime;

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
public class Connection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user1_id") // , nullable = false
    private User user1;

    @ManyToOne
    @JoinColumn(name = "user2_id") // , nullable = false
    private User user2;

    private LocalDateTime connectionDate;

    private String status; // e.g., "active", "blocked"

}