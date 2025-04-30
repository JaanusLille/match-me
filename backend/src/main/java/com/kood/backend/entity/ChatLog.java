package com.kood.backend.entity;

import jakarta.persistence.*;

@Entity
public class ChatLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @ManyToOne
    // @JoinColumn(name = "sender_id", nullable = false)
    // private User sender;

    // @ManyToOne
    // @JoinColumn(name = "chat_room_id", nullable = false)
    // private ChatRoom chatRoom;

    // @Lob
    // @Column(nullable = false)
    // private String content;

    // private LocalDateTime timestamp;

    // // Constructors
    // public ChatLog() {
    // this.timestamp = LocalDateTime.now();
    // }

    // public ChatLog(User sender, ChatRoom chatRoom, String content) {
    // this.sender = sender;
    // this.chatRoom = chatRoom;
    // this.content = content;
    // this.timestamp = LocalDateTime.now();
    // }

    // Getters and setters
    public Long getId() {
        return id;
    }

    // public User getSender() {
    // return sender;
    // }

    // public void setSender(User sender) {
    // this.sender = sender;
    // }

    // public ChatRoom getChatRoom() {
    // return chatRoom;
    // }

    // public void setChatRoom(ChatRoom chatRoom) {
    // this.chatRoom = chatRoom;
    // }

    // public String getContent() {
    // return content;
    // }

    // public void setContent(String content) {
    // this.content = content;
    // }

    // public LocalDateTime getTimestamp() {
    // return timestamp;
    // }

    // public void setTimestamp(LocalDateTime timestamp) {
    // this.timestamp = timestamp;
    // }
}
