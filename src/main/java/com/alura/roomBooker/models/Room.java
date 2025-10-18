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
@Table(name = "rooms")
@Getter
@NoArgsConstructor
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String name;

    private Integer capacity;

    private Boolean inactive;

    @OneToMany(mappedBy = "room")
    private List<Reservation> reservations;

    public Room(String name, Integer capacity) {

        if (name.isBlank()) {
            throw new IllegalArgumentException("Room name cannot be blank");
        }

        if (capacity < 0) {
            throw new IllegalArgumentException("Room capacity cannot be negative");
        }

        this.name = name;
        this.capacity = capacity;
        this.inactive = false;
    }

    public void deactivate() {
        this.inactive = true;
    }

    public void activate() {
        this.inactive = false;
    }

    public Long getId() {
        return id;
    }

    public Boolean isInactive() {
        return inactive;
    }

    public void changeName(String newName) {
        if (newName.isBlank()) {
            throw new IllegalArgumentException("Room name cannot be blank");
        }
        this.name = newName;
    }

    public void changeCapacity(Integer newCapacity) {
        if (newCapacity < 0) {
            throw new IllegalArgumentException("Room capacity cannot be negative");
        }
        this.capacity = newCapacity;
    }
}
