package shelter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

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
        return waitlist.peek();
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
        //new hashmap: string: species name + value: count.
        //loop through : animalsByName - find animal species, if not in species hashmap, then add new entry.
        Map<String, Integer> animalsBySpecies = new HashMap<>();

        for (int i= 0, i < animals.size(), i++){
            currAnimal = animals[i];
            if (currAnimals.species() not in animalsBySpecies){
                animalsBySpecies.put(currAnimals.species(), 1);
            } else {
                // update hashmap number by 1
            }
        }

        return animalsBySpecies;
    }

    /**
     * TODO(you) 2d: return the set of species in the shelter, with NO duplicates.
     * Example result: [Cat, Dog, GuardDog]   (a HashSet has no fixed order)
     *
     * Make a new HashSet<String>, add a.species() for every animal, return it.
     * You do not need to check for duplicates yourself: a Set ignores an element
     * that it already has.   ~5 lines
     */
    public Set<String> speciesSet() {
        Set<String> speciesSet = new HashSet<>();
        for (int i=0, i < animals.size(), i ++){
            String currSpecies = animals.get(i).species();
            if (currSpecies not in species){
                speciesSet.add(currSpecies);
            }

        }
        return speciesSet;
    }
}
