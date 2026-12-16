package com.siyang.animalshelter.domain;

import jakarta.persistence.Entity;

@Entity
public class Dog extends Animal {

    protected Dog() {   // for JPA
    }

    public Dog(String name, int age) {
        super(name, age);
    }

    @Override
    public String sound() {
        return "woof";
    }
}
