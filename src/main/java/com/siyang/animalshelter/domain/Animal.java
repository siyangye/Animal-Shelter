package com.siyang.animalshelter.domain;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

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
    private boolean adopted;   // false until an adoption is approved (step 11c)

    // Many animals belong to one shelter. This is the owning side: the foreign key is in the animals table.
    @ManyToOne(fetch = FetchType.LAZY)   // load the shelter only when someone uses it
    @JoinColumn(name = "shelter_id")     // the name of the foreign key column
    private Shelter shelter;

    // Many animals <-> many vaccines. This is the owning side: it describes the join table.
    @ManyToMany
    @JoinTable(
            name = "animal_vaccines",                           // the join table
            joinColumns = @JoinColumn(name = "animal_id"),      // foreign key that points to me (Animal)
            inverseJoinColumns = @JoinColumn(name = "vaccine_id") // foreign key that points to the other side (Vaccine)
    )
    private Set<Vaccine> vaccines = new HashSet<>();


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

    public boolean isAdopted() {
        return adopted;
    }

    public void markAdopted() {
        this.adopted = true;
    }

    public Shelter getShelter() {
        return shelter;
    }

    void setShelter(Shelter shelter) {   // package-private: only Shelter.addAnimal() should call it
        this.shelter = shelter;
    }

    /** Records that this animal got this vaccine. A bidirectional relation: update both sides. */
    public void addVaccine(Vaccine vaccine) {
        vaccines.add(vaccine);              // owning side: this writes the row in animal_vaccines
        vaccine.getAnimals().add(this);     // other side: keeps the objects in memory consistent
    }

    public Set<Vaccine> getVaccines() {
        return vaccines;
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
