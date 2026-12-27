package com.siyang.animalshelter.playground;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// 全部在一个 thread（main）里运行
// 运行：java src/main/java/com/siyang/animalshelter/playground/FailFastDemo.java
public class FailFastDemo {

    static List<String> newPets() {
        return new ArrayList<>(List.of("Milo", "Luna", "Coco"));
    }

    public static void main(String[] args) {
        // 1. 错误写法：for-each 里直接删
        List<String> pets = newPets();
        try {
            for (String p : pets) {                    // 背后是一个 iterator
                System.out.println("  看到 " + p);
                if (p.equals("Milo")) pets.remove(p);  // 绕过 iterator 改 list
            }
        } catch (Exception e) {
            System.out.println("1. 抛出 " + e.getClass().getSimpleName() + "，list = " + pets);
        }

        // 2. 陷阱：删倒数第二个，不报错，但最后一个被跳过
        pets = newPets();
        for (String p : pets) {
            System.out.println("  看到 " + p);          // 看不到 Coco
            if (p.equals("Luna")) pets.remove(p);
        }
        System.out.println("2. 没有异常，list = " + pets);

        // 3. 正确：用 iterator 自己的 remove()
        pets = newPets();
        Iterator<String> it = pets.iterator();
        while (it.hasNext()) {
            if (it.next().equals("Milo")) it.remove();
        }
        System.out.println("3. iterator.remove()，list = " + pets);

        // 4. 正确（最简单）：removeIf
        pets = newPets();
        pets.removeIf(p -> p.equals("Milo"));
        System.out.println("4. removeIf，list = " + pets);

        // 5. fail-safe：遍历的是旧 snapshot
        List<String> cow = new CopyOnWriteArrayList<>(newPets());
        for (String p : cow) {
            System.out.println("  看到 " + p);          // 仍看到原来的 3 个
            if (p.equals("Milo")) cow.remove(p);
        }
        System.out.println("5. CopyOnWriteArrayList，list = " + cow);
    }
}
