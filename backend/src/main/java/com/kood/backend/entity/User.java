package com.kood.backend.entity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "age", columnDefinition = "INTEGER DEFAULT 21")
    // at the moment this only applies to all previous entries, not new ones as far
    // as I can tell, ideally it should apply immediately upon creation
    private Integer age;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String passwordHash;

    @ManyToMany
    @JoinTable(name = "user_personality", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "personality_id"))
    private Set<Personality> personality = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "user_location", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "location_id"))
    private Set<Location> location = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "user_interest", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "interest_id"))
    private Set<Interest> interests = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "user_purpose", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "purpose_id"))
    private Set<PurposeOfUse> purpose = new HashSet<>();

    @OneToMany(mappedBy = "sender")
    private List<ChatLog> sentMessages;

    @OneToMany(mappedBy = "user1")
    private List<Connection> outgoingConnections;

    @OneToMany(mappedBy = "user2")
    private List<Connection> incomingConnections;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private UserPresence presence; // This need checking, how to actually implement

    // Constructors
    public User() {
    }

    public User(String email, String username, String passwordHash) {
        this.email = email;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}