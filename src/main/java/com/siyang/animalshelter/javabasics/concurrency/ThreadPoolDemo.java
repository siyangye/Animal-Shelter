package com.siyang.animalshelter.javabasics.concurrency;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Thread pool: 3 worker threads run 6 tasks.
 *
 * Benefits (interview keywords):
 *  - thread reuse:        the same 3 threads run all 6 tasks (look at the thread names)
 *  - limited concurrency: at most 3 tasks run at the same time; the others wait in the queue
 *  - less overhead:       no new thread is created for each task
 */
public class ThreadPoolDemo {

    public static void run() throws InterruptedException, ExecutionException {
        ExecutorService pool = Executors.newFixedThreadPool(3);   // 3 threads, reused for every task

        String[] names = {"Kitty", "Buddy", "Luna", "Max", "Bella", "Coco"};
        List<Future<String>> results = new ArrayList<>();

        long start = System.currentTimeMillis();
        for (String name : names) {
            Future<String> result = pool.submit(() -> vetCheck(name));   // Callable: the task returns a value
            results.add(result);                                          // submit() returns at once; the task runs later
        }

        for (Future<String> result : results) {
            System.out.println("Task result");
            System.out.println("  " + result.get());   // get() waits until this task is done
        }
        long ms = System.currentTimeMillis() - start;

        pool.shutdown();                               // accept no new tasks; finish the tasks in the queue
        pool.awaitTermination(5, TimeUnit.SECONDS);    // wait until all threads stop

        // 6 tasks x 200 ms: one thread = about 1200 ms; 3 threads = about 400 ms
        System.out.println("  6 tasks took about " + ms + " ms with 3 threads (1 thread: about 1200 ms)");
    }

    /** One task: pretend that a vet check takes 200 ms. */
    private static String vetCheck(String name) throws InterruptedException {
        Thread.sleep(200);
        return name + " checked by " + Thread.currentThread().getName();
    }
}
