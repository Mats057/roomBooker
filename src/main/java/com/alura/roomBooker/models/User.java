package com.alura.roomBooker.models;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String email;

    @OneToMany(mappedBy = "user")
    private List<Reservation> reservations;

    public User(String name, String email) {

        if (name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }

        if (email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email address");
        }

        this.name = name;
        this.email = email;
    }
}
