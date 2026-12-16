package com.siyang.animalshelter.javabasics.comparison;

import com.siyang.animalshelter.javabasics.shelter.Animal;
import com.siyang.animalshelter.javabasics.shelter.Cat;
import com.siyang.animalshelter.javabasics.shelter.Dog;

/** Comparable: compare TWO animals directly with Animal.compareTo (by id). */
public class ComparableDemo {

    public static void run() {
        Animal buddy = new Dog("Buddy", 3);   // created first -> smaller id
        Animal kitty = new Cat("Kitty", 2);   // created second -> bigger id

        System.out.println(whoComesFirst(kitty, buddy));   // Buddy (id ...) comes first
    }

    /** Turns the int from compareTo into a readable result. */
    public static String whoComesFirst(Animal a, Animal b) {
        int result = a.compareTo(b);              // this = a, other = b
        if (result < 0) {
            return label(a) + " comes first";
        } else if (result > 0) {
            return label(b) + " comes first";
        } else {
            return "same id: " + label(a);       // only the same object has the same id
        }
    }

    private static String label(Animal a) {
        return a.getName() + " (id " + a.getId() + ")";
    }
}
