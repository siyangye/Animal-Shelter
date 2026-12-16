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

    /**
     * TODO(you) 2b: 把 animal 放进这个 shelter。  2 行
     *   双向关系 (bidirectional) 要两边都更新：
     *   1. 把 animal 加进我的 list
     *   2. 告诉 animal：你的 shelter 是我 (this)
     */
    public void addAnimal(Animal animal) {
        throw new UnsupportedOperationException("TODO 2b");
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
