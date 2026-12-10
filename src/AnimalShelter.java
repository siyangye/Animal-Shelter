import shelter.Cat;
import shelter.Dog;
import shelter.IdGenerator;
import shelter.Shelter;
import vaccinated.SerializableDemo;
import vaccinated.VaccinationDemo;

// ===== Lesson 0: warm-up (your original code) =====
//
// This file is your playground. Try small things here at any time.
// The real lessons are in the "lessons" package: lessons/Lesson01_Oop.java, ...
//
// TODO(you) 0a: AnimalSound is a STATIC method. A static method belongs to the class,
//   not to one object. So you do not need `new Animal()`.
//   Change the 2 lines marked (0a) to ONE line that calls the method on the class:
//       String sound = Animal.animalSound("dog");
//   (Do 0b in Animal.java first, or use the old name AnimalSound.)
//
// TODO(you) 0c: IntelliJ shows unused code in GRAY.
//   - The import of java.util.Locale is never used -> delete it.
//   - The variable `exclaim` is made but never used -> print it with System.out.println.
//
// When done, run this file. Expected output:
//   Silvia!
//   dog oof
public class AnimalShelter {
    public static void main(String[] args) {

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
        Shelter shelter = new Shelter();
        shelter.admit(new Cat("Kitty", 2));
        shelter.admit(new Dog("Buddy", 3));
        shelter.admit(new Cat("Luna", 1));

        System.out.println("number of cats in the shelter: "+ shelter.countWhere(a -> a instanceof Cat));             // 2
        System.out.println("number of Animals under age of 3: "+ shelter.countWhere(a -> a.getAge() < 3));               // 2

    }
}
