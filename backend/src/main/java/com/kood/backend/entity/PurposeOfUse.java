package com.jaanus.backend.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class PurposeOfUse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @ManyToMany(mappedBy = "purpose")
    // private Set<User> users = new HashSet<>();

    public PurposeOfUse() {
    }

    public Long getId() {
        return id;
    }

    // public Set<User> getUsers() {
    // return users;
    // }

    // public void setUsers(Set<User> users) {
    // this.users = users;
    // }
}
