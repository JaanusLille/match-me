// package com.kood.backend.entity;

// import jakarta.persistence.*;
// import lombok.AllArgsConstructor;
// import lombok.Getter;
// import lombok.NoArgsConstructor;
// import lombok.Setter;

// @Entity
// @Table(name = "user_location_data")
// @Getter
// @Setter
// @NoArgsConstructor
// @AllArgsConstructor
// public class UserLocationData {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     private Long id;

//     @ManyToOne
//     private User user;

//     @ManyToOne
//     private LocationData location;

// }
