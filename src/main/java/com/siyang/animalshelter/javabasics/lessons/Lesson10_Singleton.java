package com.siyang.animalshelter.javabasics.lessons;

import com.siyang.animalshelter.javabasics.shelter.IdGenerator;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.siyang.animalshelter.javabasics.util.Check.check;
import static com.siyang.animalshelter.javabasics.util.Check.section;
import static com.siyang.animalshelter.javabasics.util.Check.summary;

/**
 * ===== Lesson 10: Singleton + threads =====
 *
 * 这个文件你不需要改。它启动 10 个线程，同时第一次调用 IdGenerator.getInstance()，
 * 然后数一数一共拿到了几个不同的对象。
 *
 * 你的任务在 shelter/IdGenerator.java 里：让 getInstance() 变成线程安全的。
 *
 * 注意：一个程序运行期间，单例只会被创建一次。所以每次要重新运行这个文件，
 *      才能再测试一次"第一次调用"的情况。
 */
public class Lesson10_Singleton {

    public static void main(String[] args) throws Exception {

        section("10 threads call getInstance() at the same time");

        Set<IdGenerator> seen = ConcurrentHashMap.newKeySet();   // 线程安全的 Set：记录拿到的每个对象
        CountDownLatch startSignal = new CountDownLatch(1);      // 起跑信号：让 10 个线程同时开始
        ExecutorService pool = Executors.newFixedThreadPool(10); // 线程池：10 个线程

        for (int i = 0; i < 10; i++) {
            pool.submit(() -> {
                startSignal.await();                   // 每个线程都在这里等待起跑信号
                seen.add(IdGenerator.getInstance());   // 然后同时调用 getInstance()
                return null;
            });
        }

        startSignal.countDown();                       // 起跑！
        pool.shutdown();                               // 不再接收新任务
        pool.awaitTermination(10, TimeUnit.SECONDS);   // 等待所有线程结束

        System.out.println("number of different IdGenerator objects: " + seen.size());
        check("only ONE IdGenerator object was made", 1, () -> seen.size());

        summary();
    }
}
