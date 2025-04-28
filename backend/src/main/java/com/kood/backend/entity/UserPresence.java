package com.jaanus.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class UserPresence {

    @Id
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    private boolean isOnline;

    private LocalDateTime lastSeen;

    private boolean isTyping;

    // Getters and setters
}