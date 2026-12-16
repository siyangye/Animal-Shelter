package com.siyang.animalshelter.javabasics.shelter;


/**
 * EXAMPLE (done for you). Read this first, then complete Dog.java.
 */
public class Cat extends Animal implements Vaccinated {   // Cat IS-A Animal; Vaccinated is a marker tag

    public Cat(String name, int age) {
        super(name, age);                  // call the Animal constructor. It must be the first line.
    }

    @Override                              // we implement the abstract method from Animal
    public String sound() {
        return "meow";
    }
}
