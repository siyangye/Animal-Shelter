package com.siyang.animalshelter.javabasics.vaccinated;

import com.siyang.animalshelter.javabasics.shelter.Adopter;
import com.siyang.animalshelter.javabasics.shelter.Cat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/** The JDK marker interface: Serializable. */
public class SerializableDemo {

    public static void run() {
        // Animal implements Serializable, so Cat can be turned into bytes and back.
        try {
            Cat kitty = new Cat("Kitty", 2);
            byte[] bytes = toBytes(kitty);
            Cat copy = (Cat) fromBytes(bytes);
            System.out.println("bytes written: " + bytes.length);
            System.out.println("read back: " + copy.describe());   // Kitty (2) says meow
            System.out.println("same object? " + (copy == kitty)); // false: a NEW object, made without the constructor
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("unexpected: " + e);
        }

        // Adopter does NOT implement Serializable -> ObjectOutputStream throws.
        try {
            toBytes(new Adopter("Ann", "555-0101"));
        } catch (NotSerializableException e) {                  // a subclass of IOException (checked)
            System.out.println("NotSerializableException: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("unexpected: " + e);
        }
    }

    /** Object -> bytes. ObjectOutputStream checks "instanceof Serializable" inside writeObject(). */
    static byte[] toBytes(Object obj) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(buffer)) {   // try-with-resources: closes the stream
            out.writeObject(obj);
        }
        return buffer.toByteArray();
    }

    /** Bytes -> object. */
    static Object fromBytes(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return in.readObject();
        }
    }
}
