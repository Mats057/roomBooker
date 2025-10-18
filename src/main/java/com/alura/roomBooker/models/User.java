package com.alura.roomBooker.models;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true)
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

    public void changeName(String newName) {
        if (newName.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        this.name = newName;
    }

    public void changeEmail(String newEmail) {
        if (newEmail.isBlank() || !newEmail.contains("@")) {
            throw new IllegalArgumentException("Invalid email address");
        }
        this.email = newEmail;
    }
}
