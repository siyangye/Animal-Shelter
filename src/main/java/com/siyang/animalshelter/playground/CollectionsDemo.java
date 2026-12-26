package com.siyang.animalshelter.playground;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * 独立的练习 class：演示 List、Set、Queue、Map。
 * 没有 Spring annotation，项目里其他代码也不使用它。
 */
public class CollectionsDemo {

    public static void main(String[] args) {
        listDemo();
        setDemo();
        queueDemo();
        mapDemo();
    }

    /** List：有顺序，可重复。 */
    private static void listDemo() {
        List<String> animals = new ArrayList<>();
        animals.add("Kitty");
        animals.add("Tom");
        animals.add("Kitty");

        System.out.println("== List (ArrayList) ==");
        System.out.println("all: " + animals);
        System.out.println("get(1): " + animals.get(1));
    }

    /** Set：元素唯一。HashSet 不保证顺序。 */
    private static void setDemo() {
        Set<String> names = new HashSet<>();
        names.add("Kitty");
        names.add("Tom");
        boolean added = names.add("Kitty");

        System.out.println("== Set (HashSet) ==");
        System.out.println("add duplicate: " + added);
        System.out.println("size: " + names.size());
        System.out.println("contains Tom: " + names.contains("Tom"));
    }

    /** Queue：先进先出 (FIFO)。 */
    private static void queueDemo() {
        Queue<String> waiting = new ArrayDeque<>();
        waiting.offer("Kitty");
        waiting.offer("Tom");

        System.out.println("== Queue (ArrayDeque) ==");
        System.out.println("peek: " + waiting.peek());   // 只看
        System.out.println("poll: " + waiting.poll());   // 取出并删除
        System.out.println("left: " + waiting);
    }

    /** Map：key 唯一，相同的 key 会覆盖 value。 */
    private static void mapDemo() {
        Map<String, Integer> ages = new HashMap<>();
        ages.put("Kitty", 2);
        ages.put("Tom", 5);
        ages.put("Kitty", 3);

        System.out.println("== Map (HashMap) ==");
        System.out.println("Kitty: " + ages.get("Kitty"));
        System.out.println("Bob (default): " + ages.getOrDefault("Bob", 0));
        for (Map.Entry<String, Integer> entry : ages.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }
}
