package com.kood.backend.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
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
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "birthDate")
    // at the moment this only applies to all previous entries, not new ones as far
    // as I can tell, ideally it should apply immediately upon creation
    private LocalDate birthDate;

    @Column(name = "lastSeen")
    private LocalDateTime lastSeen;

    @ManyToOne
    @JoinColumn(name = "gender_id")
    private Gender gender;

    @ManyToOne
    @JoinColumn(name = "nationality_id")
    private Nationality nationality;

    // @Setter(AccessLevel.NONE) --- cant be used, we need to be able to set to
    // convert to and from DTOs
    @Column(nullable = false)
    private String passwordHash;

    @Column(name = "profile_image_name")
    private String profileImageName;

    @ManyToMany(fetch = FetchType.LAZY, cascade = { CascadeType.MERGE })
    @JoinTable(name = "user_personality", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "personality_id"))
    private Set<Personality> personalities = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "location_id")
    private UserLocation location;

    @ManyToMany(fetch = FetchType.LAZY, cascade = { CascadeType.MERGE })
    @JoinTable(name = "user_interest", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "interest_id"))
    private Set<Interest> interests = new HashSet<>();

    // @ManyToMany
    // @JoinTable(name = "user_purpose", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "purpose_id"))
    // private Set<PurposeOfUse> purposes = new HashSet<>();


    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private MatchingFilter matchingFilter;

    @ManyToOne
    @JoinColumn(name = "purpose_id")
    private Purpose purpose;
}
