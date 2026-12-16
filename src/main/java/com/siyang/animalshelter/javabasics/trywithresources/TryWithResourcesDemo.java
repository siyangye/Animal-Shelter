package com.siyang.animalshelter.javabasics.trywithresources;

/**
 * try-with-resources: Java closes every resource in try( ... ) automatically, even when an exception happens.
 *
 *  1. normal:        2 doors are closed in REVERSE order (the last one opened is closed first)
 *  2. exception:     the body throws -> the doors are still closed, THEN catch runs
 *  3. suppressed:    the body throws AND close() throws -> we get the body's exception;
 *                    the close() exception is kept inside it as a "suppressed" exception
 */
public class TryWithResourcesDemo {

    public static void run() {
        System.out.println("  1. normal");
        try (KennelDoor a = new KennelDoor("door A", false);
             KennelDoor b = new KennelDoor("door B", false)) {
            a.feedAnimal();
            b.feedAnimal();
        }

        System.out.println("  2. exception in the body");
        try (KennelDoor a = new KennelDoor("door A", false)) {
            a.feedAnimal();
            throw new RuntimeException("the dog ran away");
        } catch (RuntimeException e) {
            System.out.println("    catch: " + e.getMessage());   // the door is already closed here
        }

        System.out.println("  3. exception in the body AND in close()");
        try (KennelDoor a = new KennelDoor("door A", true)) {
            throw new RuntimeException("the dog ran away");
        } catch (RuntimeException e) {
            System.out.println("    catch: " + e.getMessage());
            for (Throwable s : e.getSuppressed()) {
                System.out.println("    suppressed: " + s.getMessage());
            }
        }
    }
}
