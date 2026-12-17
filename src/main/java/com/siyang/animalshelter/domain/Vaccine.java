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

    // TODO(you) 3a: 把 @Transient 换成正确的关系注解。
    //   - 一种 vaccine 对很多 animal，一只 animal 也对很多 vaccine，应该用哪个注解？
    //   - 这一边【不是】owner：用 mappedBy 指向 Animal 里的字段名
    @Transient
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
