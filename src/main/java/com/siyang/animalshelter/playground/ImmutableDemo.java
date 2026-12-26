package com.siyang.animalshelter.playground;

import java.util.ArrayList;
import java.util.List;

// 运行：java src/main/java/com/siyang/animalshelter/playground/ImmutableDemo.java
public class ImmutableDemo {

    // 一个可变的 class，用来演示为什么需要 deep copy
    static class Pet {
        private String name;

        Pet(String name) { this.name = name; }
        Pet(Pet other)   { this.name = other.name; }          // copy constructor

        String getName()            { return name; }
        void setName(String name)   { this.name = name; }
    }

    // 要点1：final class —— 子类不能改变行为
    static final class AdoptionRecord {

        // 要点2：private final field —— 外部不能访问，内部不能重新赋值
        private final String adopterName;
        private final List<Pet> pets;

        AdoptionRecord(String adopterName, List<Pet> pets) {
            this.adopterName = adopterName;                   // String 本身 immutable，直接存
            // 要点3：进来时做 defensive copy（deep copy：list 和每个 Pet 都复制）
            this.pets = deepCopy(pets);
        }

        String getAdopterName() { return adopterName; }

        // 要点4：出去时也给副本，不交出原件
        List<Pet> getPets() { return deepCopy(pets); }

        // 要点5：没有 setter。需要"修改"时，返回一个新的 object
        AdoptionRecord withAdopterName(String newName) {
            return new AdoptionRecord(newName, pets);
        }

        private static List<Pet> deepCopy(List<Pet> source) {
            return source.stream().map(Pet::new).toList();    // toList() 返回不可修改的 list
        }

        @Override
        public String toString() {
            return adopterName + " " + pets.stream().map(Pet::getName).toList();
        }
    }

    public static void main(String[] args) {
        Pet milo = new Pet("Milo");
        List<Pet> input = new ArrayList<>(List.of(milo));
        AdoptionRecord record = new AdoptionRecord("Alice", input);
        System.out.println("创建后:              " + record);

        input.add(new Pet("Luna"));                           // 改传进去的 list
        System.out.println("改原 list 后:        " + record);

        milo.setName("Hacked");                               // 改传进去的 Pet
        System.out.println("改原 Pet 后:         " + record);

        record.getPets().get(0).setName("Hacked");            // 改 getter 给的 Pet
        System.out.println("改 getter 的 Pet 后: " + record);

        try {
            record.getPets().add(new Pet("Coco"));            // 改 getter 给的 list
        } catch (UnsupportedOperationException e) {
            System.out.println("getter 的 list 不能 add: " + e.getClass().getSimpleName());
        }

        AdoptionRecord renamed = record.withAdopterName("Bob");
        System.out.println("新 object:           " + renamed);
        System.out.println("原 object:           " + record);
    }
}
