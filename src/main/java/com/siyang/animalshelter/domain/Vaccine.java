package com.siyang.animalshelter.domain;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

/** A kind of vaccine, for example "Rabies". Many animals can get the same vaccine. */
@Entity
@Table(name = "vaccines")
public class Vaccine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // Not the owning side: the join table is described by animal_vaccines(animalId)
    @ManyToMany(mappedBy = "vaccines")
    private Set<Animal> animals = new HashSet<>();

    /** JPA needs a constructor with no arguments. */
    protected Vaccine() {
    }

    public Vaccine(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<Animal> getAnimals() {
        return animals;
    }
}
