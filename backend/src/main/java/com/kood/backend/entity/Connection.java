package com.kood.backend.entity;

import jakarta.persistence.*;

@Entity
public class Connection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @ManyToOne
    // @JoinColumn(name = "user1_id", nullable = false)
    // private User user1;

    // @ManyToOne
    // @JoinColumn(name = "user2_id", nullable = false)
    // private User user2;

    // @OneToOne(cascade = CascadeType.ALL)
    // @JoinColumn(name = "chat_room_id", unique = true, nullable = false)
    // private ChatRoom chatRoom;

    // private LocalDateTime connectionDate;

    // // Optional:
    // private String status; // e.g., "active", "blocked"

    // // Constructors
    // public Connection() {
    // this.connectionDate = LocalDateTime.now();
    // }

    // public Connection(User user1, User user2) {
    // this.user1 = user1;
    // this.user2 = user2;
    // this.connectionDate = LocalDateTime.now();
    // this.chatRoom = new ChatRoom(); // Create a chat room when a connection is
    // made
    // }

    // Getters and setters
    public Long getId() {
        return id;
    }

    // public User getUser1() {
    // return user1;
    // }

    // public void setUser1(User user1) {
    // this.user1 = user1;
    // }

    // public User getUser2() {
    // return user2;
    // }

    // public void setUser2(User user2) {
    // this.user2 = user2;
    // }

    // public ChatRoom getChatRoom() {
    // return chatRoom;
    // }

    // public void setChatRoom(ChatRoom chatRoom) {
    // this.chatRoom = chatRoom;
    // }

    // public LocalDateTime getConnectionDate() {
    // return connectionDate;
    // }

    // public void setConnectionDate(LocalDateTime connectionDate) {
    // this.connectionDate = connectionDate;
    // }

    // public String getStatus() {
    // return status;
    // }

    // public void setStatus(String status) {
    // this.status = status;
    // }
}