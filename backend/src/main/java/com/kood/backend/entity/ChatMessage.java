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
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) // optional = false: This relationship is mandatory — a chat message must be
                                 // tied to a Connection.
    @JoinColumn(name = "connection_id")
    private Connection connection;

    @ManyToOne(optional = false)
    @JoinColumn(name = "sender_id")
    private User sender;
    // No recipient because we are binding these chats to the Connection itself,
    // which can be expanded upon in the future and is easier to maintain and use

    @Lob // Large Object — used for storing large text or binary data
    @Column(nullable = false, columnDefinition = "TEXT") // Forces the DB to use a TEXT column type, which is more
                                                         // appropriate for longer messages
                                                         // (no length limit like with varchar(255))
    private String content;

    private LocalDateTime timestamp = LocalDateTime.now();
    // Can add message edits, read receipts, message reactions if needed
}
