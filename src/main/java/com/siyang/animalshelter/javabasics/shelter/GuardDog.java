package com.siyang.animalshelter.javabasics.shelter;

/**
 * A dog that is both a Pet and a Guardian. (Lesson 1)
 *
 * Interview Q: "What is the Diamond Problem? How does Java resolve it?"  (Notion section 6)
 *
 * Pet and Guardian BOTH have a default method greet(). GuardDog implements both,
 * so Java does not know which greet() to use. Java forces GuardDog to override greet().
 *
 * EXPERIMENT: delete the whole greet() method below and look at the red error in IntelliJ.
 *             Then press Cmd + Z to bring it back.
 */
public class GuardDog extends Dog implements Pet, Guardian {

    public GuardDog(String name, int age) {
        super(name, age);
    }

    @Override
    public String greet() {
        return Pet.super.greet() + ", then " + Guardian.super.greet();
    }
}
