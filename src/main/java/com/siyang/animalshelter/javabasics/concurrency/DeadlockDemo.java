package com.siyang.animalshelter.javabasics.concurrency;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.ArrayList;
import java.util.List;

/**
 * Deadlock: two threads move animals between two kennels. Each move needs BOTH kennel locks.
 *
 *  - Opposite order: mover-1 locks A then B; mover-2 locks B then A.
 *    Each thread holds one lock and waits for the other one forever.
 *  - Fix: both threads lock in the SAME order (A then B). Then there is no circular wait.
 *
 * The 4 conditions (all must be true): mutual exclusion, hold and wait, no preemption, circular wait.
 * The fix removes "circular wait".
 */
public class DeadlockDemo {

    public static void run() throws InterruptedException {
        System.out.println("  opposite lock order: " + moveAnimals());
    }

    private static String moveAnimals() throws InterruptedException {
        Object kennelA = new Object();   // any object can be used as a lock
        Object kennelB = new Object();

        Thread mover1 = new Thread(() -> move(kennelA, kennelB), "mover-1");       // A, then B
        Thread mover2 = new Thread(() -> move(kennelB, kennelA), "mover-2");       // B, then A -> deadlock
//        Thread mover2 = new Thread(() -> move(kennelA, kennelB), "mover-2");     // fix: A, then B (same order)

        mover1.setDaemon(true);   // daemon thread: if it is stuck, the JVM can still exit
        mover2.setDaemon(true);
        mover1.start();
        mover2.start();

        mover1.join(1000);        // wait at most 1 second for each thread
        mover2.join(1000);

        if (mover1.isAlive() || mover2.isAlive()) {
            return "DEADLOCK, stuck threads: " + deadlockedThreadNames();
        }
        return "both moves finished";
    }

    private static void move(Object from, Object to) {
        synchronized (from) {             // 1st lock
            sleep(100);                   // give the other thread time to take its 1st lock
            synchronized (to) {           // 2nd lock: waits here while the other thread holds it
                // move the animal (nothing to do in this demo)
            }
        }
    }

    /** The JVM can find deadlocks itself. jstack and VisualVM use the same information. */
    private static List<String> deadlockedThreadNames() {
        ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        long[] ids = bean.findDeadlockedThreads();
        List<String> names = new ArrayList<>();
        if (ids != null) {
            for (ThreadInfo info : bean.getThreadInfo(ids)) {
                names.add(info.getThreadName() + " waits for a lock held by " + info.getLockOwnerName());
            }
        }
        return names;
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
