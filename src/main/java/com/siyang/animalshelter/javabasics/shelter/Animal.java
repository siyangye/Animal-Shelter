package com.siyang.animalshelter.javabasics.shelter;

import java.io.Serializable;

/**
 * An animal in the shelter. (Lesson 1)
 *
 * Interview Q: "What are the four pillars of OOP?"  (Notion section 6)
 *
 *  - ABSTRACTION:   this class is `abstract`. You cannot write `new Animal(...)`.
 *                   It says WHAT every animal can do (sound()), not HOW.
 *  - ENCAPSULATION: the fields are `private`. Other classes use the getters,
 *                   and only haveBirthday() can change the age.
 *  - INHERITANCE:   Cat and Dog `extends Animal`, so they get name, age,
 *                   getName(), describe() ... without writing them again.
 *  - POLYMORPHISM:  describe() calls sound(). The JVM runs the Cat or Dog
 *                   version, depending on the real object.
 */
public abstract class Animal implements Serializable, Comparable<Animal> {   // marker interface: "this can be serialized"

    // Version number of the serialized form. Change it when the fields change in an incompatible way.
    private static final long serialVersionUID = 1L;

    private final int id;        // final: given once by IdGenerator, never changes
    private final String name;   // final: the name never changes after the constructor
    private int age;             // not final: haveBirthday() changes it

    /** protected: only subclasses (and classes in this package) can call it. */
    protected Animal(String name, int age) {
        this.id = IdGenerator.getInstance().nextId();   // the singleton: every new animal gets the next number
        this.name = name;
        this.age = age;
    }

    /** ABSTRACT method: no body here. Every subclass MUST implement it. */
    public abstract String sound();

    /** A normal method that all subclasses inherit. */
    public String describe() {
        return name + " (" + age + ") says " + sound();
    }

    /** The class name of the real object: "Cat", "Dog", "GuardDog". (Lesson 2) */
    public String species() {
        return getClass().getSimpleName();
    }

    public void haveBirthday() {
        age++;      // the same as: age = age + 1;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public int getId() {
        return id;
    }

    @Override //override method from Comparable interface:
    public int compareTo(Animal other) {
        return Integer.compare(this.id, other.id);   // natural order: by id, small -> large (id is final and unique)
    }
}
