package com.siyang.animalshelter.javabasics.shelter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.Comparator;
import java.util.function.Predicate;

/**
 * The shelter keeps its animals in collections. (Lesson 2)
 *
 * Interview Q: "What Java collections exist? List vs Set vs Queue vs Map?"  (Notion section 7)
 *
 *   List  - ordered, allows duplicates      -> all animals, in the order they arrived
 *   Map   - key -> value, fast lookup        -> find an animal by its name
 *   Queue - first in, first out (FIFO)       -> people who wait to adopt
 *   Set   - no duplicates                    -> the species we have
 *
 * The field types are INTERFACES (List, Map, Queue). The objects are
 * IMPLEMENTATIONS (ArrayList, HashMap, ArrayDeque). This is polymorphism again:
 * we can change the implementation later and nothing else must change.
 */
public class Shelter {

    private final List<Animal> animals = new ArrayList<>();
    private final Map<String, Animal> animalsByName = new HashMap<>();
    private final Queue<String> waitlist = new ArrayDeque<>();
    private final Set<Adopter> adopters = new HashSet<>();     // Lesson 3: needs Adopter.equals() + hashCode()
    private final int capacity;                                // Lesson 6: max number of animals

    /** EXAMPLE: no capacity given -> use 100. this(...) calls the OTHER constructor below. */
    public Shelter() {
        this(100);
    }

    /** EXAMPLE: constructor overloading: same name, different parameters. */
    public Shelter(int capacity) {
        this.capacity = capacity;
    }

    /** EXAMPLE: a new animal arrives. We put it in the List AND in the Map. */
    public void admit(Animal animal) {
        animals.add(animal);                               // List: add at the end
        animalsByName.put(animal.getName(), animal);       // Map: key = name, value = animal
    }

    /** EXAMPLE */
    public int count() {
        return animals.size();                             // List uses size(), not length()
    }

    /** EXAMPLE: loop over a List and build a new List. */
    public List<String> names() {
        List<String> result = new ArrayList<>();
        for (Animal a : animals) {
            result.add(a.getName());
        }
        return result;
    }

    /** EXAMPLE: a person joins the end of the waitlist. */
    public void joinWaitlist(String person) {
        waitlist.offer(person);                            // Queue: add at the END
    }

    /**
     * TODO(you) 2a: find an animal by its name. Return null if there is none.
     *
     * Use the Map, not a loop: a Map lookup is O(1), a loop over the List is O(n).
     * Hint: one Map method takes a key and returns its value (or null).   ~1 line
     */
    public Animal findByName(String name) {
        return animalsByName.get(name);
    }

    /**
     * TODO(you) 2b: take the FIRST person out of the waitlist and return them.
     * Return null if the waitlist is empty.
     *
     * Queue methods:
     *   offer(x)  add at the end              (add(x)     does the same, but throws if full)
     *   poll()    remove + return the first   (remove()   does the same, but throws if empty)
     *   peek()    return the first, keep it   (element()  does the same, but throws if empty)
     * Which one returns null when the queue is empty?   ~1 line
     */
    public String nextAdopter() {
        return waitlist.poll();
    }

    /**
     * TODO(you) 2c: count how many animals of each species we have.
     * Example result: {Cat=2, Dog=1, GuardDog=1}
     *
     * Steps:
     *   1. Map<String, Integer> counts = new HashMap<>();
     *   2. for each animal a in `animals`:
     *        String key = a.species();
     *        put key -> (the old count, or 0 if the key is not there yet) + 1
     *        Hint: counts.getOrDefault(key, 0)
     *   3. return counts
     *   ~6 lines
     */
    public Map<String, Integer> countBySpecies() {
        Map<String, Integer> counts = new HashMap<>();
        for (Animal a : animals) {
            String key = a.species();
            counts.put(key, counts.getOrDefault(key, 0) + 1);
        }
        return counts;
    }

    /**
     * TODO(you) 2d: return the set of species in the shelter, with NO duplicates.
     * Example result: [Cat, Dog, GuardDog]   (a HashSet has no fixed order)
     *
     * Make a new HashSet<String>, add a.species() for every animal, return it.
     * You do not need to check for duplicates yourself: a Set ignores an element
     * that it already has.   ~5 lines
     */
    public Set<String> species() {
        Set<String> result = new HashSet<>();
        for (Animal a : animals) {
            result.add(a.species());
        }
        return result;
    }

    // ===================== Lesson 3 =====================

    /** 依赖 Adopter 的 equals() + hashCode()（3a、3b）。 */
    public boolean registerAdopter(Adopter adopter) {
        // TODO 3c: 加进 adopters；新的人返回 true，已存在返回 false（1 行）
        // 提示：Set.add() 本身就返回这个 boolean
        return adopters.add(adopter);
    }

    /** EXAMPLE */
    public int adopterCount() {
        return adopters.size();
    }

    /** fail-fast：for-each 循环里调用 animals.remove() 会抛出 ConcurrentModificationException。 */
    public int removeOlderThan(int maxAge) {
        // TODO 3d: 删除 age > maxAge 的动物，List 和 Map 都要删，返回删除的数量（约 12 行）
        // Iterator<Animal> it = animals.iterator();
        // while (it.hasNext()) { Animal a = it.next(); if (...) { it.remove(); animalsByName.remove(...); count++; } }
        int count = 0;
        Iterator<Animal> it = animals.iterator();
        while (it.hasNext()) {
            Animal a = it.next();
            if (a.getAge() > maxAge) {
                it.remove();                        // remove through the Iterator, not animals.remove()
                animalsByName.remove(a.getName());
                count++;
            }
        }
        return count;
    }

    // ===================== Lesson 6: exceptions =====================

    /** CHECKED exception: `throws` in the signature tells every caller "you must handle this". */

    /** UNCHECKED exception: no `throws` needed in the signature. Compare with findByName(), which returns null. */
    public Animal getByName(String name) {
        Animal animal = animalsByName.get(name);
        if (animal == null) {
            throw new AnimalNotFoundException(name);       // unchecked: no `throws` needed above
        }
        return animal;
    }

    /** OPTIONAL: the return type itself says "there may be no animal". Compare with findByName() and getByName(). */
    public Optional<Animal> findAnimal(String name) {
        return Optional.ofNullable(animalsByName.get(name));   // null -> Optional.empty(); not null -> Optional.of(animal)
    }

    /** Counts the animals that match the condition. The CALLER decides the condition (a lambda). */
    public int countWhere(Predicate<Animal> condition) {
        int n = 0;
        for (Animal a : animals) {          // Shelter does the loop
            if (condition.test(a)) {        // the caller's lambda decides
                n++;
            }
        }
        return n;
    }

    /** Comparable: sort by the animals' OWN natural order (Animal.compareTo -> by id). */
    public List<String> sortedNames() {
        List<Animal> copy = new ArrayList<>(animals);
        copy.sort(null);                               // null = no Comparator -> sort() calls a.compareTo(b)
        return namesOf(copy);
    }

    /** Comparator: the CALLER decides the order (a lambda), like countWhere() with Predicate. */
    public List<String> sortedNamesBy(Comparator<Animal> order) {
        List<Animal> copy = new ArrayList<>(animals);
        copy.sort(order);                              // sort() calls order.compare(a, b) many times
        return namesOf(copy);
    }

    private static List<String> namesOf(List<Animal> list) {
        List<String> result = new ArrayList<>();
        for (Animal a : list) {
            result.add(a.getName());
        }
        return result;
    }
}
