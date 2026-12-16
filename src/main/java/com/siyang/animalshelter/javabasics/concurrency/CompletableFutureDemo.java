package com.siyang.animalshelter.javabasics.concurrency;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * CompletableFuture: an adoption needs 2 slow checks (200 ms each).
 *
 *  1. serial:      run the checks one after another                -> about 400 ms
 *  2. thenCombine: run the checks at the same time, then join them -> about 200 ms
 *  3. thenApply / thenCompose: build a pipeline of steps
 *  4. exceptionally: give a fallback value when a step fails
 *
 * All async steps use our own thread pool (the 2nd argument of supplyAsync).
 */
public class CompletableFutureDemo {

    public static void run() {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            serial();
            parallel(pool);
            pipeline(pool);
            failure(pool);
        } finally {
            pool.shutdown();
        }
    }

    // 1. serial: main does both checks itself
    private static void serial() {
        long start = System.currentTimeMillis();
        String vet = vetCheck("Kitty");
        String home = homeCheck("Alice");
        print("serial - no multithreading", vet + " + " + home, start);
    }

    // 2. parallel: both checks start at once; thenCombine joins the 2 results
    private static void parallel(ExecutorService pool) {
        long start = System.currentTimeMillis();
        CompletableFuture<String> vet = CompletableFuture.supplyAsync(() -> vetCheck("Kitty"), pool);
        CompletableFuture<String> home = CompletableFuture.supplyAsync(() -> homeCheck("Alice"), pool);

        CompletableFuture<String> both = vet.thenCombine(home, (v, h) -> v + " + " + h);
        print("thenCombine", both.join(), start);          // join(): wait for the result, like get()
    }

    // 3. pipeline: find the adopter -> change the result -> start another async check
    private static void pipeline(ExecutorService pool) {
        long start = System.currentTimeMillis();
        String result = CompletableFuture
                .supplyAsync(() -> findAdopter("Kitty"), pool)                               // "alice"
                .thenApply(name -> name.toUpperCase())                                       // "ALICE": normal value -> value
                .thenCompose(name -> CompletableFuture.supplyAsync(() -> homeCheck(name), pool)) // value -> another future
                .join();
        print("thenApply/thenCompose", result, start);
    }

    // 4. failure: the vet check throws; exceptionally returns a fallback value instead
    private static void failure(ExecutorService pool) {
        long start = System.currentTimeMillis();
        String result = CompletableFuture
                .supplyAsync(() -> vetCheck(""), pool)
                .exceptionally(ex -> "vet check failed: " + ex.getCause().getMessage())
                .join();
        print("exceptionally", result, start);
    }

    // ===== slow operations (200 ms each) =====

    private static String vetCheck(String animal) {
        sleep(200);
        if (animal.isEmpty()) {
            throw new IllegalArgumentException("no animal name");
        }
        return "vet OK for " + animal + " (" + Thread.currentThread().getName() + ")";
    }

    private static String homeCheck(String adopter) {
        sleep(200);
        return "home OK for " + adopter + " (" + Thread.currentThread().getName() + ")";
    }

    private static String findAdopter(String animal) {
        sleep(200);
        return "alice";
    }

    private static void print(String label, String result, long start) {
        long ms = System.currentTimeMillis() - start;
        System.out.println("  " + label + " (" + ms + " ms): " + result);
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
