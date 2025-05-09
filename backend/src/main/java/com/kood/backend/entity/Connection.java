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
    @JoinColumn(name = "user1_id", nullable = false)
    private User user1;

    @ManyToOne
    @JoinColumn(name = "user2_id", nullable = false)
    private User user2;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "chat_room_id", unique = true, nullable = false)
    private ChatRoom chatRoom;

    private LocalDateTime connectionDate;

    // Optional:
    private String status; // e.g., "active", "blocked"

    public Connection(User user1, User user2) {
        this.user1 = user1;
        this.user2 = user2;
        this.connectionDate = LocalDateTime.now();
        this.chatRoom = new ChatRoom(); // Create a chat room when a connection is made
    }
}