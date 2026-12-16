package com.siyang.animalshelter.javabasics;

import com.siyang.animalshelter.javabasics.shelter.Animal;
import com.siyang.animalshelter.javabasics.shelter.Cat;
import com.siyang.animalshelter.javabasics.shelter.Dog;
import com.siyang.animalshelter.javabasics.shelter.IdGenerator;
import com.siyang.animalshelter.javabasics.shelter.Shelter;
import com.siyang.animalshelter.javabasics.vaccinated.SerializableDemo;
import com.siyang.animalshelter.javabasics.vaccinated.VaccinationDemo;
import com.siyang.animalshelter.javabasics.comparison.ComparableDemo;
import com.siyang.animalshelter.javabasics.concurrency.CompletableFutureDemo;
import com.siyang.animalshelter.javabasics.concurrency.DeadlockDemo;
import com.siyang.animalshelter.javabasics.concurrency.RaceConditionDemo;
import com.siyang.animalshelter.javabasics.concurrency.ThreadPoolDemo;
import com.siyang.animalshelter.javabasics.optional.OptionalDemo;
import com.siyang.animalshelter.javabasics.trywithresources.TryWithResourcesDemo;

import java.util.Comparator;

// ===== Lesson 0: warm-up (your original code) =====
//
// This file is your playground. Try small things here at any time.
// The real lessons are in the "lessons" package: lessons/Lesson01_Oop.java, ...
//
//
// When done, run this file. Expected output:
//   Silvia!
//   dog oof
public class JavaBasicsDemo {
    public static void main(String[] args) throws Exception {   // the concurrency demos throw checked exceptions

        IdGenerator g1 = IdGenerator.getInstance();
        IdGenerator g2 = IdGenerator.getInstance();
        System.out.println(g1 == g2);          // true: the same object

        System.out.println(g1.nextId());       // 1
        System.out.println(g2.nextId());       // 2: g2 is the same object, so it shares count
        System.out.println(g1.nextId());       // 3

        // IdGenerator g3 = new IdGenerator(); // compile error: IdGenerator() has private access

        //--- marker interface ---
        VaccinationDemo.run();     // our own marker: Vaccinated
        SerializableDemo.run();    // the JDK marker: Serializable

        //--- functional interface: Predicate ---
        // Create Luna FIRST (smallest id), then admit in another order: Kitty, Buddy, Luna.
        Animal luna  = new Cat("Luna", 1);
        Animal kitty = new Cat("Kitty", 2);
        Animal buddy = new Dog("Buddy", 3);

        Shelter shelter = new Shelter();
        shelter.admit(kitty);
        shelter.admit(buddy);
        shelter.admit(luna);

        System.out.println("number of cats in the shelter: "+ shelter.countWhere(a -> a instanceof Cat));             // 2
        System.out.println("number of Animals under age of 3: "+ shelter.countWhere(a -> a.getAge() < 3));               // 2

        //--- Comparable: the animal's own natural order (by id) ---
        ComparableDemo.run();                                                      // compare TWO animals
        System.out.println("ids: Luna=" + luna.getId() + ", Kitty=" + kitty.getId() + ", Buddy=" + buddy.getId());
        System.out.println("natural order (id): " + shelter.sortedNames());        // [Luna, Kitty, Buddy]


        //--- Comparator: the caller decides the order (here: by age, & by name ) ---
        Comparator<Animal> byAge = (a, b) -> Integer.compare(a.getAge(), b.getAge());
        System.out.println("by age: " + shelter.sortedNamesBy(byAge));            // [Luna, Kitty, Buddy]

        Comparator<Animal> byName = (a, b) -> a.getName().compareTo(b.getName());   // String.compareTo: A -> Z
        System.out.println("by name: " + shelter.sortedNamesBy(byName));          // [Buddy, Kitty, Luna]

        //--- multi-threading ---
//        System.out.println("--- thread pool ---");
//        ThreadPoolDemo.run();
//        System.out.println("--- race condition ---");
//        RaceConditionDemo.run();
//        System.out.println("--- deadlock ---");
//        DeadlockDemo.run();
        System.out.println("--- CompletableFuture ---");
        CompletableFutureDemo.run();

        //--- Optional ---
        System.out.println("--- Optional ---");
        OptionalDemo.run(shelter);

        //--- try-with-resources ---
        System.out.println("--- try-with-resources ---");
        TryWithResourcesDemo.run();
    }
}
