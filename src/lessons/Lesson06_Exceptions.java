package lessons;

import shelter.AnimalNotFoundException;
import shelter.Cat;
import shelter.Dog;
import shelter.Shelter;
import shelter.ShelterFullException;
import util.Check;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static util.Check.check;
import static util.Check.section;
import static util.Check.summary;

/**
 * ===== Lesson 6: Checked vs Unchecked exceptions =====
 *
 * Interview Q: "What is the difference between checked and unchecked exceptions? Give examples."
 *
 *                 Throwable
 *                /         \
 *            Error          Exception                 <- CHECKED (except RuntimeException)
 *     (OutOfMemoryError,    /        \
 *      StackOverflowError) IOException   RuntimeException   <- UNCHECKED
 *                          SQLException  NullPointerException, IllegalArgumentException,
 *                          (checked)     IndexOutOfBoundsException, NumberFormatException
 *
 * Your TODOs:
 *   6a  ShelterFullException constructor   shelter/ShelterFullException.java
 *   6b  Shelter.tryAdmit()                 shelter/Shelter.java
 *   6c  Shelter.getByName()                shelter/Shelter.java
 *   6d  admitAndReport()                   at the bottom of THIS file
 */
public class Lesson06_Exceptions {

    public static void main(String[] args) {

        section("Unchecked: the compiler does NOT force you to catch them (examples)");
        check("bad number text", "NumberFormatException", () -> thrown(() -> Integer.parseInt("abc")));
        check("call a method on null", "NullPointerException", () -> thrown(() -> {
            String s = null;
            return s.length();
        }));
        check("index out of range", "IndexOutOfBoundsException", () -> thrown(() -> List.of(1, 2).get(5)));
        check("NumberFormatException IS-A RuntimeException", true,
                () -> new NumberFormatException() instanceof RuntimeException);

        section("Checked: the compiler FORCES you to catch them or declare `throws` (examples)");
        check("read a file that does not exist", "NoSuchFileException", () -> {
            try {
                Files.readString(Path.of("no-such-file.txt"));   // remove try/catch -> compile error
                return "no exception";
            } catch (IOException e) {                            // NoSuchFileException IS-A IOException
                return e.getClass().getSimpleName();
            }
        });
        check("IOException is NOT a RuntimeException", false, () -> {
            Object e = new IOException();
            return e instanceof RuntimeException;
        });

        section("6a  your own CHECKED exception");
        check("6a  getMessage() returns the message", "full", () -> new ShelterFullException("full").getMessage());
        check("6a  it IS-A Exception", true, () -> {
            Object e = new ShelterFullException("x");
            return e instanceof Exception;
        });
        check("6a  it is NOT a RuntimeException, so it is checked", false, () -> {
            Object e = new ShelterFullException("x");
            return e instanceof RuntimeException;
        });

        section("your own UNCHECKED exception (example)");
        check("AnimalNotFoundException IS-A RuntimeException", true, () -> {
            Object e = new AnimalNotFoundException("Rex");
            return e instanceof RuntimeException;
        });

        section("6b  tryAdmit() throws a checked exception");
        check("6b  two animals fit in a shelter of capacity 2", 2, () -> {
            Shelter small = new Shelter(2);
            small.tryAdmit(new Cat("Kitty", 2));
            small.tryAdmit(new Dog("Buddy", 3));
            return small.count();
        });
        check("6b  the third animal -> ShelterFullException", "ShelterFullException", () -> {
            Shelter small = fullShelterOfTwo();
            return thrown(() -> {
                small.tryAdmit(new Cat("Luna", 1));
                return null;
            });
        });
        check("6b  the message has the capacity", "Shelter is full (capacity 2)", () -> {
            Shelter small = fullShelterOfTwo();
            try {
                small.tryAdmit(new Cat("Luna", 1));
                return "no exception";
            } catch (ShelterFullException e) {
                return e.getMessage();
            }
        });

        section("6c  getByName() throws an unchecked exception");
        check("6c  finds Kitty", "Kitty", () -> fullShelterOfTwo().getByName("Kitty").getName());
        check("6c  Nobody -> AnimalNotFoundException", "AnimalNotFoundException",
                () -> thrown(() -> fullShelterOfTwo().getByName("Nobody")));
        check("6c  the message", "No animal named Nobody", () -> {
            try {
                fullShelterOfTwo().getByName("Nobody");
                return "no exception";
            } catch (AnimalNotFoundException e) {
                return e.getMessage();
            }
        });

        section("6d  handle the checked exception with try / catch");
        check("6d  space left", "admitted Luna", () -> admitAndReport(new Shelter(5), new Cat("Luna", 1)));
        check("6d  no space", "rejected: Shelter is full (capacity 2)",
                () -> admitAndReport(fullShelterOfTwo(), new Cat("Luna", 1)));

        summary();
    }

    /**
     * Try to admit the animal. Do NOT let the exception go out of this method.
     *   success -> "admitted Luna"
     *   full    -> "rejected: " + the exception message
     */
    static String admitAndReport(Shelter shelter, Cat cat) {
        // TODO 6d: 用 try { shelter.tryAdmit(cat); return "admitted " + 名字; } catch (ShelterFullException e) { return "rejected: " + e.getMessage(); }（约 6 行）
        // 试一试：先只写 shelter.tryAdmit(cat); 不加 try/catch，看 IntelliJ 报什么错
        throw new UnsupportedOperationException("TODO 6d: admitAndReport()");
    }

    // ---------- helpers (you do not need to change these) ----------

    /** A shelter with capacity 2 and two animals: Kitty and Buddy. Uses admit(), so it works before 6b. */
    static Shelter fullShelterOfTwo() {
        Shelter s = new Shelter(2);
        s.admit(new Cat("Kitty", 2));
        s.admit(new Dog("Buddy", 3));
        return s;
    }

    /** Runs the step and returns the simple name of the exception it throws, or "no exception". */
    static String thrown(Check.Step step) {
        try {
            step.run();
            return "no exception";
        } catch (UnsupportedOperationException e) {
            throw e;                                   // a TODO: let Check show ⏳
        } catch (Exception e) {
            return e.getClass().getSimpleName();
        }
    }
}
