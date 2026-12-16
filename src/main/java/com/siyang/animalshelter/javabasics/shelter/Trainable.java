package com.siyang.animalshelter.javabasics.shelter;

/**
 * Animals that can learn tricks. (Lesson 1)
 *
 * Interview Q: "Interface vs abstract class?"  (Notion section 6)
 *  - A class can EXTEND only 1 class, but can IMPLEMENT many interfaces.
 *  - An interface has no fields (state) and no constructor.
 *  - An interface says what a class CAN DO; an abstract class says what it IS.
 *
 * Dog is an Animal (extends) and can do tricks (implements Trainable).
 * Cat does not implement Trainable.
 */
public interface Trainable {

    /** Abstract method: every class that implements Trainable must write it. */
    String doTrick();

    /** DEFAULT method (Java 8+): it has a body. Classes get it for free and may override it. */
    default String trainingLevel() {
        return "basic";
    }
}
