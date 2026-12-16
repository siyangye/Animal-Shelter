package com.siyang.animalshelter.javabasics.concurrency;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Race condition: 4 threads add 1 to the same counter, 100_000 times each.
 * The correct result is 400_000.
 *
 *  - UnsafeCounter:       count++ is 3 steps (read -> add 1 -> write). Two threads can read the
 *                         same old value, so one update is lost. The result is usually LESS.
 *  - SynchronizedCounter: synchronized lets only ONE thread run the method at a time (monitor lock).
 *  - AtomicCounter:       AtomicInteger does the 3 steps as one atomic step (CAS), without a lock.
 */
public class RaceConditionDemo {

    static class UnsafeCounter {
        private int count = 0;

        void increment() {
            count++;                       // NOT atomic: read -> add 1 -> write
        }

        int get() {
            return count;
        }
    }

    static class SynchronizedCounter {
        private int count = 0;

        synchronized void increment() {    // a thread must get the lock on "this" before it can enter
            count++;
        }

        synchronized int get() {
            return count;
        }
    }

    static class AtomicCounter {
        private final AtomicInteger count = new AtomicInteger(0);

        void increment() {
            count.incrementAndGet();       // atomic: CAS (compare-and-swap), no lock
        }

        int get() {
            return count.get();
        }
    }

    private static final int THREADS = 4;
    private static final int TIMES = 100_000;

    public static void run() throws InterruptedException {
        UnsafeCounter unsafe = new UnsafeCounter();
        SynchronizedCounter sync = new SynchronizedCounter();
        AtomicCounter atomic = new AtomicCounter();

        runInParallel(() -> unsafe.increment());
        runInParallel(() -> sync.increment());
        runInParallel(() -> atomic.increment());

        System.out.println("  expected:     " + THREADS * TIMES);
        System.out.println("  unsafe:       " + unsafe.get() + "   <- usually less: lost updates");
        System.out.println("  synchronized: " + sync.get());
        System.out.println("  atomic:       " + atomic.get());
    }

    /** Starts 4 threads. Each thread runs the action 100_000 times. Returns when all are done. */
    private static void runInParallel(Runnable action) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        for (int t = 0; t < THREADS; t++) {
            pool.submit(() -> {
                for (int i = 0; i < TIMES; i++) {
                    action.run();
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);
    }
}
