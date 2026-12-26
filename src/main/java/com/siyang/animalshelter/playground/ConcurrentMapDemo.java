package com.siyang.animalshelter.playground;

import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 独立的练习 class：比较 HashMap、synchronizedMap、ConcurrentHashMap。
 * 场景：统计动物被查看的次数。项目里其他代码不使用它。
 */
public class ConcurrentMapDemo {

    private static final int THREADS = 8;
    private static final int TIMES = 100_000;
    private static final String[] SPECIES = {"Cat", "Dog", "Bird", "Rabbit"};

    public static void main(String[] args) throws InterruptedException {
        mergeDemo();
        getThenPutDemo();
        iterationDemo();
        speedDemo();
    }

    /** merge：整个「读 + 改 + 写」在 synchronizedMap 和 CHM 上是 atomic。 */
    private static void mergeDemo() throws InterruptedException {
        System.out.println("== merge, expected " + (THREADS * TIMES) + " ==");
        System.out.println("HashMap:           " + countWithMerge(new HashMap<>()));
        System.out.println("synchronizedMap:   " + countWithMerge(Collections.synchronizedMap(new HashMap<>())));
        System.out.println("ConcurrentHashMap: " + countWithMerge(new ConcurrentHashMap<>()));
    }

    /** 陷阱：get 和 put 各自安全，合起来不是 atomic。 */
    private static void getThenPutDemo() throws InterruptedException {
        Map<String, Integer> views = new ConcurrentHashMap<>();
        run(() -> {
            for (int i = 0; i < TIMES; i++) {
                views.put("Cat", views.getOrDefault("Cat", 0) + 1);
            }
        });
        System.out.println("== get then put on ConcurrentHashMap ==");
        System.out.println("Cat: " + views.get("Cat") + " (expected " + (THREADS * TIMES) + ")");
    }

    /** 遍历时修改 map。只用一个 thread 就能看出区别。 */
    private static void iterationDemo() {
        System.out.println("== modify while iterating ==");
        System.out.println("synchronizedMap:   " + iterateAndAdd(Collections.synchronizedMap(new HashMap<>())));
        System.out.println("ConcurrentHashMap: " + iterateAndAdd(new ConcurrentHashMap<>()));
    }

    private static String iterateAndAdd(Map<String, Integer> map) {
        map.put("Cat", 1);
        map.put("Dog", 1);
        try {
            for (String key : map.keySet()) {
                map.put("Bird", 1);
            }
            return "ok " + map.size() + " keys";
        } catch (ConcurrentModificationException e) {
            return "ConcurrentModificationException";
        }
    }

    /** 粗略计时：不是严格的 benchmark，数字每次、每台机器都不同。 */
    private static void speedDemo() throws InterruptedException {
        System.out.println("== rough timing ==");
        compare("4 keys, all writes      ", 4, 1);
        compare("10000 keys, all writes  ", 10_000, 1);
        compare("10000 keys, mostly reads", 10_000, 20);
    }

    private static void compare(String label, int keys, int writeEvery) throws InterruptedException {
        long sync = 0;
        long concurrent = 0;
        for (int round = 0; round < 3; round++) {   // 前两轮让 JVM 热身，取最后一轮
            sync = time(Collections.synchronizedMap(new HashMap<>()), keys, writeEvery);
            concurrent = time(new ConcurrentHashMap<>(), keys, writeEvery);
        }
        System.out.println(label + ": synchronizedMap " + sync
                + " ms, ConcurrentHashMap " + concurrent + " ms");
    }

    /** 每 writeEvery 次操作写一次，其余是读。 */
    private static long time(Map<Integer, Integer> map, int keys, int writeEvery) throws InterruptedException {
        for (int k = 0; k < keys; k++) {
            map.put(k, 0);
        }
        long start = System.nanoTime();
        run(() -> {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            for (int i = 0; i < TIMES * 5; i++) {
                int key = random.nextInt(keys);
                if (i % writeEvery == 0) {
                    map.merge(key, 1, Integer::sum);
                } else {
                    map.get(key);
                }
            }
        });
        return (System.nanoTime() - start) / 1_000_000;
    }

    private static int countWithMerge(Map<String, Integer> map) throws InterruptedException {
        map.clear();
        run(() -> {
            for (int i = 0; i < TIMES; i++) {
                map.merge(SPECIES[i % SPECIES.length], 1, Integer::sum);
            }
        });
        return map.values().stream().mapToInt(Integer::intValue).sum();
    }

    private static void run(Runnable task) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            Thread thread = new Thread(task);
            thread.setUncaughtExceptionHandler((t, e) -> { });  // HashMap 可能出错，不打印
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
    }
}
