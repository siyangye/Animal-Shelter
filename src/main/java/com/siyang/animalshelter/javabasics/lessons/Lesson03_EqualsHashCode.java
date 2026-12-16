package com.siyang.animalshelter.javabasics.lessons;

import com.siyang.animalshelter.javabasics.shelter.Adopter;
import com.siyang.animalshelter.javabasics.shelter.Cat;
import com.siyang.animalshelter.javabasics.shelter.Dog;
import com.siyang.animalshelter.javabasics.shelter.GuardDog;
import com.siyang.animalshelter.javabasics.shelter.Shelter;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import static com.siyang.animalshelter.javabasics.util.Check.check;
import static com.siyang.animalshelter.javabasics.util.Check.section;
import static com.siyang.animalshelter.javabasics.util.Check.summary;

/**
 * ===== Lesson 3: equals() / hashCode(), fail-fast vs fail-safe =====
 *
 * Interview questions in this lesson (Notion section 7):
 *   - What is the difference between == and equals()?
 *   - What is the contract between equals() and hashCode()? What breaks if you override only one?
 *   - How does HashMap find a key?  (hashCode() picks the bucket, equals() finds the key in it)
 *   - Fail-fast vs fail-safe iterators? What is ConcurrentModificationException?
 *
 * Your TODOs:
 *   3a  Adopter.equals()            shelter/Adopter.java
 *   3b  Adopter.hashCode()          shelter/Adopter.java
 *   3c  Shelter.registerAdopter()   shelter/Shelter.java
 *   3d  Shelter.removeOlderThan()   shelter/Shelter.java
 *
 * Read the comment at the top of Adopter.java first.
 */
public class Lesson03_EqualsHashCode {

    public static void main(String[] args) {

        section("== vs equals() (examples)");
        String s1 = "Kitty";
        String s2 = new String("Kitty");          // new String(...) always makes a new object
        check("== compares REFERENCES: two different String objects", false, () -> s1 == s2);
        check("equals() compares CONTENT", true, () -> s1.equals(s2));

        Cat k1 = new Cat("Kitty", 2);
        Cat k2 = new Cat("Kitty", 2);
        check("Animal does not override equals(), so it works like ==", false, () -> k1.equals(k2));

        Adopter ann1 = new Adopter("Ann", "555-0101");
        Adopter ann2 = new Adopter("Ann", "555-0101");   // a DIFFERENT object with the SAME data
        Adopter bob = new Adopter("Bob", "555-0202");

        check("ann1 == ann2 is false: two objects in memory", false, () -> ann1 == ann2);

        section("3a  Adopter.equals()");
        check("3a  an object equals itself", true, () -> ann1.equals(ann1));
        check("3a  same name and phone -> equal", true, () -> ann1.equals(ann2));
        check("3a  different person -> not equal", false, () -> ann1.equals(bob));
        check("3a  same name, different phone -> not equal", false,
                () -> ann1.equals(new Adopter("Ann", "555-9999")));
        check("3a  null -> false (no NullPointerException)", false, () -> ann1.equals(null));
        check("3a  an object of another class -> false", false, () -> ann1.equals("Ann"));

        section("3b  Adopter.hashCode()");
        check("3b  equal objects have equal hash codes", true, () -> ann1.hashCode() == ann2.hashCode());
        check("3b  HashSet sees ann2 as a duplicate of ann1", 1, () -> {
            Set<Adopter> set = new HashSet<>();
            set.add(ann1);
            set.add(ann2);
            return set.size();
        });
        check("3b  HashMap finds the value with an EQUAL key (not the same object)", "Buddy", () -> {
            Map<Adopter, String> adoptedPet = new HashMap<>();
            adoptedPet.put(ann1, "Buddy");
            return adoptedPet.get(ann2);
        });

        section("equals() WITHOUT hashCode() is a bug (example)");
        OnlyEquals x1 = new OnlyEquals("Ann");
        OnlyEquals x2 = new OnlyEquals("Ann");
        check("x1.equals(x2) is true", true, () -> x1.equals(x2));
        check("...but a HashSet cannot find x2: hashCode() sends it to a different bucket", false, () -> {
            Set<OnlyEquals> set = new HashSet<>();
            set.add(x1);
            return set.contains(x2);
        });

        section("3c  registerAdopter() uses a Set<Adopter>");
        Shelter shelter = new Shelter();
        check("3c  Ann is new", true, () -> shelter.registerAdopter(ann1));
        check("3c  an equal Ann is NOT new", false, () -> shelter.registerAdopter(ann2));
        check("3c  Bob is new", true, () -> shelter.registerAdopter(bob));
        check("3c  so we have 2 adopters", 2, () -> {
            Shelter t = new Shelter();
            t.registerAdopter(ann1);
            t.registerAdopter(ann2);
            t.registerAdopter(bob);
            return t.adopterCount();
        });

        section("fail-fast vs fail-safe (examples)");
        check("fail-fast: for-each + list.remove() throws", "ConcurrentModificationException", () -> {
            List<String> names = new ArrayList<>(List.of("Kitty", "Buddy", "Luna"));
            try {
                for (String n : names) {
                    if (n.equals("Kitty")) {
                        names.remove(n);          // changes the list behind the iterator's back
                    }
                }
                return "no exception";
            } catch (ConcurrentModificationException e) {
                return e.getClass().getSimpleName();
            }
        });
        check("fail-safe: CopyOnWriteArrayList loops over a COPY, so remove() is allowed",
                List.of("Buddy", "Luna"), () -> {
            List<String> names = new CopyOnWriteArrayList<>(List.of("Kitty", "Buddy", "Luna"));
            for (String n : names) {
                if (n.equals("Kitty")) {
                    names.remove(n);
                }
            }
            return names;
        });
        check("fail-safe: the loop still saw the OLD copy (3 items), not the new list", 3, () -> {
            List<String> names = new CopyOnWriteArrayList<>(List.of("Kitty", "Buddy", "Luna"));
            int seen = 0;
            for (String n : names) {
                names.remove(n);
                seen++;
            }
            return seen;
        });

        section("3d  removeOlderThan() with an Iterator");
        check("3d  removes Buddy (3) and Rex (5), returns 2", 2, () -> fourAnimals().removeOlderThan(2));
        check("3d  the List keeps the others, in order", List.of("Kitty", "Luna"), () -> {
            Shelter t = fourAnimals();
            t.removeOlderThan(2);
            return t.names();
        });
        check("3d  Rex is also gone from the Map", null, () -> {
            Shelter t = fourAnimals();
            t.removeOlderThan(2);
            return t.findByName("Rex");
        });
        check("3d  Kitty is still in the Map", "Kitty", () -> {
            Shelter t = fourAnimals();
            t.removeOlderThan(2);
            return t.findByName("Kitty").getName();
        });

        summary();
    }

    /** Makes a new shelter with Kitty (2), Buddy (3), Luna (1), Rex (5). */
    static Shelter fourAnimals() {
        Shelter t = new Shelter();
        t.admit(new Cat("Kitty", 2));
        t.admit(new Dog("Buddy", 3));
        t.admit(new Cat("Luna", 1));
        t.admit(new GuardDog("Rex", 5));
        return t;
    }

    /** EXAMPLE of a BROKEN class: it overrides equals() but forgets hashCode(). */
    static class OnlyEquals {
        private final String name;

        OnlyEquals(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            OnlyEquals other = (OnlyEquals) o;
            return name.equals(other.name);
        }
        // no hashCode()  ->  Object.hashCode() is used: different objects get different numbers
    }
}
