package com.siyang.animalshelter.domain;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/** The JPA entity for an animal. */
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

    // TODO(you) 2a: 把 @Transient 换成正确的关系注解。
    //   - 很多 animal 属于一个 shelter，应该用哪个注解？加上 fetch = FetchType.LAZY
    //   - 这一边是 owner（外键在这张表里）：用 @JoinColumn 把外键列命名为 "shelter_id"
    @Transient
    private Shelter shelter;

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

    public Shelter getShelter() {
        return shelter;
    }

    void setShelter(Shelter shelter) {   // package-private: only Shelter.addAnimal() should call it
        this.shelter = shelter;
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
