package com.siyang.animalshelter.domain;

import jakarta.persistence.Entity;

@Entity
public class GuardDog extends Dog {

    protected GuardDog() {   // for JPA
    }

    public GuardDog(String name, int age) {
        super(name, age);
    }
}
