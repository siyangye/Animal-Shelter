package lessons;

import shelter.Animal;
import shelter.Cat;
import shelter.Dog;
import shelter.GuardDog;
import shelter.Trainable;

import java.util.ArrayList;
import java.util.List;

import static util.Check.check;
import static util.Check.section;
import static util.Check.summary;

/**
 * ===== Lesson 1: OOP =====
 *
 * Interview questions in this lesson (Notion section 6):
 *   ★ What are the four pillars of OOP?
 *   - Interface vs abstract class
 *   - The Diamond Problem
 *
 * Your TODOs (search for "TODO(you)"):
 *   1a  shelter/Dog.java       sound()
 *   1b  shelter/Dog.java       doTrick()
 *   1c  shelter/GuardDog.java  greet()
 *   1d  this file              collectSounds()
 *
 * How to run: click the green ▶ next to main() below.
 */
public class Lesson01_Oop {

    public static void main(String[] args) {

        Cat kitty = new Cat("Kitty", 2);
        Dog buddy = new Dog("Buddy", 3);
        GuardDog rex = new GuardDog("Rex", 5);

        section("Example (already works)");
        check("Cat says meow", "meow", () -> kitty.sound());
        check("Cat describe()", "Kitty (2) says meow", () -> kitty.describe());

        section("Inheritance: Dog extends Animal");
        check("1a  Dog says woof", "woof", () -> buddy.sound());
        check("1a  Dog inherits describe() from Animal", "Buddy (3) says woof", () -> buddy.describe());

        section("Encapsulation: age can change only through haveBirthday()");
        check("age before birthday", 2, () -> kitty.getAge());
        kitty.haveBirthday();
        check("age after birthday", 3, () -> kitty.getAge());
        // kitty.age = 10;        <- remove the // : it does not compile, because age is private

        section("Abstraction");
        // Animal a = new Animal("X", 1);   <- remove the // : it does not compile, because Animal is abstract
        check("a Cat object IS an Animal", true, () -> kitty instanceof Animal);

        section("Interface: Dog implements Trainable");
        check("Dog is Trainable", true, () -> buddy instanceof Trainable);
        check("Cat is not Trainable", false, () -> kitty instanceof Trainable);
        check("1b  Dog doTrick()", "Buddy rolls over", () -> buddy.doTrick());
        check("default method trainingLevel()", "basic", () -> buddy.trainingLevel());

        section("Polymorphism: one variable type, different behavior");
        List<Animal> animals = List.of(kitty, buddy, rex);
        check("1d  collectSounds()", List.of("meow", "woof", "woof"), () -> collectSounds(animals));

        Trainable trainable = rex;    // a GuardDog object, seen through the Trainable type
        check("1b  GuardDog inherits doTrick() from Dog", "Rex rolls over", () -> trainable.doTrick());

        section("Diamond Problem: GuardDog implements Pet AND Guardian");
        check("1c  GuardDog greet()", "wags tail, then barks at strangers", () -> rex.greet());

        summary();
    }

    /**
     * TODO(you) 1d: return a list with the sound of each animal, in the same order.
     *
     * Steps:
     *   1. Make an empty list:          List<String> sounds = new ArrayList<>();
     *   2. Loop with a for-each:        for (Animal a : animals) { ... }
     *   3. Inside the loop, add a.sound() to the list.
     *   4. After the loop, return the list.
     *
     * Notice: `a` has the type Animal, but a.sound() runs the Cat or Dog version.
     * This is POLYMORPHISM.
     */
    static List<String> collectSounds(List<Animal> animals) {
        List<String> sounds = new ArrayList<>();
        for (Animal a : animals) {
            sounds.add(a.sound());
        }
        return sounds;
    }
}
