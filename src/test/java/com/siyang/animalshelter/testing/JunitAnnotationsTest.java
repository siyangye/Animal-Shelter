package com.siyang.animalshelter.testing;

import com.siyang.animalshelter.domain.Cat;
import com.siyang.animalshelter.domain.Shelter;
import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Stage 5, step 10a: JUnit 5 annotations. No Spring here: a plain Java test.
 * Run: ./mvnw test -Dtest=JunitAnnotationsTest
 *
 * Every lifecycle method writes a word into the static list "events".
 * The last method (afterAll) checks that the words came in the order that YOU predicted.
 * prediction: all tests run, last one is skipped.
 */
class JunitAnnotationsTest {

    /** Shared by all tests, so it must be static. */
    static final List<String> events = new ArrayList<>();

    /**
     * TODO(you) 10a-5: write your PREDICTION here, BEFORE you run the test.
     * Words that exist: "beforeAll", "beforeEach", "test", "afterEach", "afterAll".
     * Count the tests carefully: one of them is disabled (see 10a-6).
     * Example of the form: List.of("beforeAll", "beforeEach", ...)
     */
    static final List<String> EXPECTED = List.of( "beforeAll",
            "beforeEach", "test", "afterEach",
            "beforeEach", "test", "afterEach",
            "beforeEach", "test", "afterEach",
            "afterAll");

    /** A new Shelter for every test. */
    Shelter shelter;

    /** A normal field. Think: what is its value at the start of each test? */
    int counter = 0;

    // TODO(you) 10a-1: add the annotation that runs this method ONCE, before the first test.
    //   Hint: JUnit calls it before it creates any test object. What must the method be?
    @BeforeAll
    static void startAll() {
        events.add("beforeAll");
    }

    // TODO(you) 10a-2: add the annotation that runs this method before EACH test.
    @BeforeEach
    void setUp() {
        events.add("beforeEach");
        shelter = new Shelter("Happy Paws", 2);
    }

    // TODO(you) 10a-3: add the annotation that runs this method after EACH test.
    @AfterEach
    void tearDown() {
        events.add("afterEach");
    }

    // TODO(you) 10a-4: add the annotation that runs this method ONCE, after the last test.
    @AfterAll
    static void finishAll() {
        events.add("afterAll");
        assertThat(events).containsExactlyElementsOf(EXPECTED);
    }

    // ---- the tests (do not change the bodies) ----

    @Test
    @DisplayName("a new shelter starts empty")
    void newShelterStartsEmpty() {
        events.add("test");
        assertEquals(0, shelter.getAnimals().size());
    }

    @Test
    @DisplayName("adding an animal fills the shelter")
    void addingAnimalFillsTheShelter() {
        events.add("test");
        shelter.addAnimal(new Cat("Kitty", 2));
        assertEquals(1, shelter.getAnimals().size());
    }

    @Test
    void aFieldStartsFreshInEveryTest() {
        events.add("test");
        counter++;
        assertEquals(1, counter);
    }

    @Test
    @Disabled("The feature does not exist yet")
    void notReadyYet() {
        events.add("test");
        fail("This feature does not exist yet");
    }
}
