package com.siyang.animalshelter.domain;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * The Spring Boot version of your Animal class. Compare it with javabasics/shelter/Animal.java.
 */
@Entity                                                  // this class is mapped to a database table
@Table(name = "animals")                                 // the name of the table
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)    // Cat, Dog, GuardDog share this ONE table
@DiscriminatorColumn(name = "species")                   // this column tells which subclass a row is
public abstract class Animal {

    @Id                                                  // primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // the database makes the id (replaces IdGenerator)
    private Long id;                                     // null until the animal is saved

    private String name;   // not final: JPA creates an empty object first, then fills the fields
    private int age;

    /** JPA needs a constructor with no arguments. */
    protected Animal() {
    }

    protected Animal(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public abstract String sound();

    public String species() {
        return getClass().getSimpleName();
    }

    public void update(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
}
