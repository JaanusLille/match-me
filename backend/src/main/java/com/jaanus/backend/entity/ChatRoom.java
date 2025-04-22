package com.jaanus.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
@Entity
public class ChatRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime creationDate;

    @OneToOne(mappedBy = "chatRoom")
    private Connection connection;

    @OneToMany(mappedBy = "chatRoom")
    private List<ChatLog> chatLogs;

    // Constructors
    public ChatRoom() {
        this.creationDate = LocalDateTime.now();
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public Connection getConnection() {
        return connection;
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }

    public List<ChatLog> getChatLogs() {
        return chatLogs;
    }

    public void setChatLogs(List<ChatLog> chatLogs) {
        this.chatLogs = chatLogs;
    }
}