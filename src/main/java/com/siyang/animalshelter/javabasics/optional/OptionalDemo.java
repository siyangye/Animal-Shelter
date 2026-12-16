package com.siyang.animalshelter.javabasics.optional;

import com.siyang.animalshelter.javabasics.shelter.Animal;
import com.siyang.animalshelter.javabasics.shelter.AnimalNotFoundException;
import com.siyang.animalshelter.javabasics.shelter.Shelter;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Optional: a box that holds ONE value, or nothing.
 * shelter.findAnimal(name) returns Optional<Animal>: the caller must handle "no animal".
 *
 * This version uses NO lambdas. The lambda version of each step is in a comment, so you can compare.
 */
public class OptionalDemo {

    public static void run(Shelter shelter) {
        // 1. found: the box has Kitty
        System.out.println("  Kitty:  " + nameOrDefault(shelter, "Kitty"));

        // 2. not found: the box is empty -> use a default value
        System.out.println("  Nobody: " + nameOrDefault(shelter, "Nobody"));

        // 3. not found is an error -> orElseThrow() throws our own exception
        try {
            Animal animal = shelter.findAnimal("Nobody").orElseThrow(new NotFound("Nobody"));
            // lambda version: .orElseThrow(() -> new AnimalNotFoundException("Nobody"))
            System.out.println("  found " + animal.getName());
        } catch (AnimalNotFoundException e) { // error handling - throw exception
            System.out.println("  orElseThrow: " + e.getMessage());
        }
    }

    // Open the box: value inside -> its name; empty box -> "not found".
    // lambda version: shelter.findAnimal(name).map(a -> a.getName()).orElse("not found")
    private static String nameOrDefault(Shelter shelter, String name) {
        Optional<Animal> box = shelter.findAnimal(name);
        if (box.isPresent()) {
            Animal animal = box.get();          // get() is safe here: we checked isPresent() first
            return animal.getName();
        }
        return "not found";
    }

    // orElseThrow() needs a Supplier: an object with a get() method that MAKES the exception.
    // Optional calls get() only when the box is empty. The lambda () -> new ... is a short way to write this class.
    private static class NotFound implements Supplier<AnimalNotFoundException> {
        private final String name;

        NotFound(String name) {
            this.name = name;
        }

        @Override
        public AnimalNotFoundException get() {
            return new AnimalNotFoundException(name);
        }
    }
}
