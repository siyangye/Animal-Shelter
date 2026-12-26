package com.siyang.animalshelter.playground;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * 独立的练习 class：演示 Serializable。
 * 把 object 变成 bytes，再从 bytes 读回一个新的 object。数据只放在内存里，不写文件。
 */
public class SerializableDemo {

    /** 有标签：同意被序列化。 */
    static class Pet implements Serializable {
        private static final long serialVersionUID = 1L;   // class 的版本号
        String name;
        transient String secretNote;                       // transient：不写出去

        Pet(String name, String secretNote) {
            this.name = name;
            this.secretNote = secretNote;
        }
    }

    /** 没有标签。 */
    static class Toy {
        String name = "ball";
    }

    /** 有标签，但字段 Toy 没有标签。 */
    static class PetWithToy implements Serializable {
        private static final long serialVersionUID = 1L;
        Toy toy = new Toy();
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        // 1. object → bytes → 新的 object
        Pet original = new Pet("Kitty", "bites strangers");
        byte[] bytes = serialize(original); //jdk会检查：original是不是 instance of : serializable.
        Pet copy = (Pet) deserialize(bytes);

        System.out.println("== 1. round trip ==");
        System.out.println("bytes: " + bytes.length);
        System.out.println("name: " + copy.name);
        System.out.println("secretNote: " + copy.secretNote);
        System.out.println("same object: " + (copy == original));

        // 2. 没有标签
        System.out.println("== 2. no tag ==");
        tryToSerialize(new Toy());

        // 3. 有标签，但里面的字段没有
        System.out.println("== 3. tagged class, untagged field ==");
        tryToSerialize(new PetWithToy());
    }

    private static byte[] serialize(Object object) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(buffer)) {
            out.writeObject(object);
        }
        return buffer.toByteArray();
    }

    private static Object deserialize(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return in.readObject();   // 只对自己信任的数据这样做
        }
    }

    private static void tryToSerialize(Object object) throws IOException {
        try {
            serialize(object);
            System.out.println("ok");
        } catch (NotSerializableException e) {
            System.out.println("NotSerializableException: " + e.getMessage());
        }
    }
}
