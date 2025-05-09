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
public class UserPresence {

    @Id
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    private boolean isOnline;

    private LocalDateTime lastSeen;

    private boolean isTyping;
}