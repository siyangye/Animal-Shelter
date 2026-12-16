package com.siyang.animalshelter.domain;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/** One shelter has many animals. */
@Entity
@Table(name = "shelters")
public class Shelter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int capacity;

    // mappedBy: Animal.shelter owns this relation (no extra column or table is made for this list).
    // cascade: when we persist or merge a shelter, do the same to the animals in this list.
    @OneToMany(mappedBy = "shelter", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Animal> animals = new ArrayList<>();

    /** JPA needs a constructor with no arguments. */
    protected Shelter() {
    }

    public Shelter(String name, int capacity) {
        this.name = name;
        this.capacity = capacity;
    }

    /** Puts the animal in this shelter. The relation is bidirectional, so we update both sides. */
    public void addAnimal(Animal animal) {
        animals.add(animal);      // shelter -> animal: keeps the Java list correct
        animal.setShelter(this);  // animal -> shelter: the owning side, this sets shelter_id in the database
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<Animal> getAnimals() {
        return animals;
    }
}
