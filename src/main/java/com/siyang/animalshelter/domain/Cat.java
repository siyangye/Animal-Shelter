package com.siyang.animalshelter.domain;

import jakarta.persistence.Entity;

@Entity
public class Cat extends Animal {

    protected Cat() {   // for JPA
    }

    public Cat(String name, int age) {
        super(name, age);
    }

    @Override
    public String sound() {
        return "meow";
    }
}
