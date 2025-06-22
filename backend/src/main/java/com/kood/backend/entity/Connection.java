package com.kood.backend.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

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

    @JoinColumn(name = "sender_id")
    private Long sender;

    @JoinColumn(name = "receiver_id")
    private Long receiver;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    private Instant lastMessageTimestamp;

    private String status;

    @PrePersist // Runs before persisting(saving) to the database
    protected void onCreate() {
        createdAt = Instant.now();
    }
    // @PrePersist // Runs before persisting(saving) to the database
    // protected void onCreate() {
    // timestamp = LocalDateTime.now();
    // }

}