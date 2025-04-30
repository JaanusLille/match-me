package com.kood.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class ChatRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // private final LocalDateTime creationDate;

    // @OneToOne(mappedBy = "chatRoom")
    // private Connection connection;

    // @OneToMany(mappedBy = "chatRoom")
    // private List<ChatLog> chatLogs;

    // // Constructors
    // public ChatRoom() {
    // this.creationDate = LocalDateTime.now();
    // }

    // Getters and setters
    public Long getId() {
        return id;
    }

    // public LocalDateTime getCreationDate() {
    // return creationDate;
    // }

    // public Connection getConnection() {
    // return connection;
    // }

    // public void setConnection(Connection connection) {
    // this.connection = connection;
    // }

    // public List<ChatLog> getChatLogs() {
    // return chatLogs;
    // }

    // public void setChatLogs(List<ChatLog> chatLogs) {
    // this.chatLogs = chatLogs;
    // }
}