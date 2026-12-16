package com.siyang.animalshelter.javabasics.trywithresources;

/**
 * A resource that must be closed after use (like a file, a database connection, a network socket).
 * implements AutoCloseable -> it can be used in try-with-resources, and Java calls close() for us.
 */
public class KennelDoor implements AutoCloseable {

    private final String name;
    private final boolean brokenLock;   // true -> close() throws, to show a suppressed exception

    public KennelDoor(String name, boolean brokenLock) {
        this.name = name;
        this.brokenLock = brokenLock;
        System.out.println("    open " + name);
    }

    public void feedAnimal() {
        System.out.println("    feed the animal behind " + name);
    }

    @Override
    public void close() {
        System.out.println("    close " + name);
        if (brokenLock) {
            throw new IllegalStateException("lock of " + name + " is broken");
        }
    }
}
