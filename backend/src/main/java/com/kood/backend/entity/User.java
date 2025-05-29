package com.kood.backend.entity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "age")
    // at the moment this only applies to all previous entries, not new ones as far
    // as I can tell, ideally it should apply immediately upon creation
    private Integer age;

    @Column(unique = true, nullable = false)
    private String username;

    // @Setter(AccessLevel.NONE) --- cant be used, we need to be able to set to
    // convert to and from DTOs
    @Column(nullable = false)
    private String passwordHash;

    @ManyToMany
    @JoinTable(name = "user_personality", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "personality_id"))
    private Set<Personality> personalities = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "user_location", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "location_id"))
    private Set<Location> location = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "user_interest", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "interest_id"))
    private Set<Interest> interests = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "user_purpose", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "purpose_id"))
    private Set<PurposeOfUse> purposes = new HashSet<>();

    @OneToMany(mappedBy = "senderId")
    private List<ChatMessage> sentMessages;

    @JsonIgnore
    @OneToMany(mappedBy = "user1") // , cascade = CascadeType.PERSIST
    private List<Connection> outgoingConnections; // This shows connections I have initiated

    @JsonIgnore
    @OneToMany(mappedBy = "user2") // , cascade = CascadeType.PERSIST
    private List<Connection> incomingConnections; // The reverse, connections sent to me(connection entity with their
                                                  // own status whatever it is)

    @JsonIgnore
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private UserActivity activity; // This needs checking, how to actually implement

}
