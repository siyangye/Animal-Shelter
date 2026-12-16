package com.siyang.animalshelter.domain;

/** An animal that protects a house. Used for the Diamond Problem in GuardDog. (Lesson 1) */
public interface Guardian {
    default String greet() {
        return "barks at strangers";
    }
}
