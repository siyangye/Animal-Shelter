package com.siyang.animalshelter.javabasics.lessons;

import com.siyang.animalshelter.javabasics.shelter.Cat;
import com.siyang.animalshelter.javabasics.shelter.Dog;
import com.siyang.animalshelter.javabasics.shelter.GuardDog;
import com.siyang.animalshelter.javabasics.shelter.Shelter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.siyang.animalshelter.javabasics.util.Check.check;
import static com.siyang.animalshelter.javabasics.util.Check.section;
import static com.siyang.animalshelter.javabasics.util.Check.summary;

/**
 * ===== Lesson 2: Collections =====
 *
 * Interview questions in this lesson (Notion section 7):
 *   - What Java collections exist? Differences between List, Set, Queue and Map?
 *
 * Your TODOs (all in shelter/Shelter.java):
 *   2a  findByName()       Map
 *   2b  nextAdopter()      Queue
 *   2c  countBySpecies()   Map + loop
 *   2d  species()          Set
 *
 * Read the EXAMPLE methods in Shelter.java first.
 */
public class Lesson02_Collections {

    public static void main(String[] args) {

        Cat kitty = new Cat("Kitty", 2);
        Dog buddy = new Dog("Buddy", 3);
        Cat luna = new Cat("Luna", 1);
        GuardDog rex = new GuardDog("Rex", 5);

        Shelter shelter = new Shelter();
        shelter.admit(kitty);
        shelter.admit(buddy);
        shelter.admit(luna);
        shelter.admit(rex);

        section("List: ordered, allows duplicates (examples)");
        check("count()", 4, () -> shelter.count());
        check("names() keeps the arrival order", List.of("Kitty", "Buddy", "Luna", "Rex"), () -> shelter.names());

        List<String> list = new ArrayList<>();
        list.add("Cat");
        list.add("Cat");
        check("a List keeps duplicates", 2, () -> list.size());
        check("get(index) reads by position", "Cat", () -> list.get(0));

        section("Set: no duplicates (example)");
        Set<String> set = new HashSet<>();
        set.add("Cat");
        set.add("Cat");      // ignored: "Cat" is already in the set
        check("a Set ignores duplicates", 1, () -> set.size());
        check("contains() is fast in a HashSet", true, () -> set.contains("Cat"));

        section("Map: key -> value");
        check("2a  findByName(\"Buddy\") returns the Buddy object", buddy, () -> shelter.findByName("Buddy"));
        check("2a  findByName(\"Nobody\") returns null", null, () -> shelter.findByName("Nobody"));

        section("Queue: first in, first out");
        shelter.joinWaitlist("Ann");
        shelter.joinWaitlist("Bob");
        check("2b  the first person in is the first out", "Ann", () -> shelter.nextAdopter());
        check("2b  then the second person", "Bob", () -> shelter.nextAdopter());
        check("2b  an empty queue gives null", null, () -> shelter.nextAdopter());

        section("Map: count by key");
        check("2c  countBySpecies()", Map.of("Cat", 2, "Dog", 1, "GuardDog", 1), () -> shelter.countBySpecies());

        section("Set: unique values");
        check("2d  species()", Set.of("Cat", "Dog", "GuardDog"), () -> shelter.species());

        summary();
    }
}
