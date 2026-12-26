package com.siyang.animalshelter.playground;

import java.util.concurrent.CountDownLatch;

/**
 * 独立的练习 class：演示 race condition、synchronized、deadlock。
 * 场景：动物收容所统计领养数量。项目里其他代码不使用它。
 */
public class ConcurrencyDemo {

    private static final int TIMES = 100_000;

    static class Counter {
        private int count;

        void unsafeAdd() {
            count++;                      // 读、加 1、写：三步，不是 atomic
        }

        synchronized void safeAdd() {     // 同一时间只有一个 thread 能进来
            count++;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        raceConditionDemo();
        deadlockDemo();
        lockOrderingDemo();
    }

    private static void raceConditionDemo() throws InterruptedException {
        Counter unsafe = new Counter();
        runTwice(() -> {
            for (int i = 0; i < TIMES; i++) {
                unsafe.unsafeAdd();
            }
        });

        Counter safe = new Counter();
        runTwice(() -> {
            for (int i = 0; i < TIMES; i++) {
                safe.safeAdd();
            }
        });

        System.out.println("== race condition ==");
        System.out.println("expected: " + (2 * TIMES));
        System.out.println("unsafe:   " + unsafe.count);
        System.out.println("safe:     " + safe.count);
    }

    /** 两个 thread 按相反顺序拿两把锁，一定 deadlock。 */
    private static void deadlockDemo() throws InterruptedException {
        Object animalLock = new Object();
        Object shelterLock = new Object();
        CountDownLatch bothHoldOne = new CountDownLatch(2);

        Thread t1 = lockBoth(animalLock, shelterLock, bothHoldOne);
        Thread t2 = lockBoth(shelterLock, animalLock, bothHoldOne);

        t1.join(500);   // 最多等 0.5 秒，demo 自己不会卡住
        t2.join(500);

        System.out.println("== deadlock ==");
        System.out.println("t1: " + t1.getState());
        System.out.println("t2: " + t2.getState());
    }

    private static Thread lockBoth(Object first, Object second, CountDownLatch latch) {
        Thread thread = new Thread(() -> {
            synchronized (first) {
                latch.countDown();
                try {
                    latch.await();        // 等对方也拿到第一把锁
                } catch (InterruptedException e) {
                    return;
                }
                synchronized (second) {   // 永远拿不到
                    System.out.println("never printed");
                }
            }
        });
        thread.setDaemon(true);           // daemon：程序结束时不等它
        thread.start();
        return thread;
    }

    /** 解决办法：所有 thread 按同一顺序拿锁。 */
    private static void lockOrderingDemo() throws InterruptedException {
        Object animalLock = new Object();
        Object shelterLock = new Object();
        Counter done = new Counter();

        runTwice(() -> {
            synchronized (animalLock) {
                synchronized (shelterLock) {
                    done.safeAdd();
                }
            }
        });

        System.out.println("== same lock order ==");
        System.out.println("finished threads: " + done.count);
    }

    private static void runTwice(Runnable task) throws InterruptedException {
        Thread a = new Thread(task);
        Thread b = new Thread(task);
        a.start();
        b.start();
        a.join();       // 等两个 thread 做完
        b.join();
    }
}
