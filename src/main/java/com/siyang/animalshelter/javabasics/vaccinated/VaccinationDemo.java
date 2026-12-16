package com.siyang.animalshelter.javabasics.vaccinated;

import com.siyang.animalshelter.javabasics.shelter.Animal;
import com.siyang.animalshelter.javabasics.shelter.Cat;
import com.siyang.animalshelter.javabasics.shelter.Dog;
import com.siyang.animalshelter.javabasics.shelter.Vaccinated;

/** Our own marker interface: Vaccinated. Cat has the tag, Dog does not. */
public class VaccinationDemo {

    public static void run() {
        System.out.println(adopt(new Cat("Kitty", 2)));    // Kitty can be adopted
        System.out.println(adopt(new Dog("Buddy", 3)));    // Buddy is not vaccinated
    }

    /** The CHECK side of a marker interface: the interface does nothing, this instanceof does. */
    static String adopt(Animal animal) {
        if (!(animal instanceof Vaccinated)) {
            return animal.getName() + " is not vaccinated";
        }
        return animal.getName() + " can be adopted";
    }
}
