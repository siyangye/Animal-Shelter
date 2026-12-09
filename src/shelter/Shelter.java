package shelter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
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
    private final Set<Adopter> adopters = new HashSet<>();     // Lesson 3: needs Adopter.equals() + hashCode()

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

    /**
     * TODO(you) 3c: 把一个人加进 adopters 这个 Set。
     * 如果是新的人，返回 true；如果已经有一个【相等】的人登记过了，返回 false。
     *
     * 提示：Set.add() 本身就会返回一个 boolean，意思正好就是这个。   约 1 行
     * 这个方法能正确工作，前提是 Adopter 的 equals() 和 hashCode() 写对了（3a、3b）。
     */
    public boolean registerAdopter(Adopter adopter) {
        throw new UnsupportedOperationException("TODO 3c: registerAdopter()");
    }

    /** EXAMPLE */
    public int adopterCount() {
        return adopters.size();
    }

    /**
     * TODO(you) 3d: 删除所有年龄【大于】maxAge 的动物（age > maxAge）。
     * List 和 Map 里【都要】删除。返回一共删除了几只。
     *
     * 面试题："fail-fast 和 fail-safe 迭代器 (iterator) 有什么区别？"
     *
     * 这里【不能】用 for-each 循环加 animals.remove(a)：
     *   ArrayList 的 iterator 是 FAIL-FAST 的。它在循环过程中发现 List 被改动了，
     *   就会抛出 ConcurrentModificationException。（Lesson03 里有演示。）
     *
     * 要用 Iterator，并且通过【iterator 自己】来删除：
     *   Iterator<Animal> it = animals.iterator();
     *   while (it.hasNext()) {
     *       Animal a = it.next();
     *       if ( ... a 的年龄太大 ... ) {
     *           it.remove();                       // 安全：iterator 自己知道这次改动
     *           ... 也从 Map 里删除 a（key 是它的名字）...
     *           ... 计数 +1 ...
     *       }
     *   }
     *   约 12 行
     */
    public int removeOlderThan(int maxAge) {
        throw new UnsupportedOperationException("TODO 3d: removeOlderThan()");
    }
}
