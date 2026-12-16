package com.siyang.animalshelter.javabasics.shelter;

/** An animal that lives with a family. Used for the Diamond Problem in GuardDog. (Lesson 1) */
public interface Pet {
    default String greet() {
        return "wags tail";
    }
}
