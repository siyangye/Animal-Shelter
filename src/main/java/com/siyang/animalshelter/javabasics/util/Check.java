package com.siyang.animalshelter.javabasics.util;

import java.util.Objects;

/**
 * A very small test helper. Each lesson uses it to check your code.
 *
 *   ✅  the check passed
 *   ❌  the check failed (it shows what was expected and what you got)
 *   ⏳  you have not done this TODO yet
 *
 * You do not need to change this file.
 */
public final class Check {

    private static int passed = 0;
    private static int failed = 0;
    private static int todo = 0;

    private Check() {
        // private constructor: nobody can create a Check object; use the static methods
    }

    /** Runs one check. The lambda returns the value your code makes. */
    public static void check(String name, Object expected, Step step) {
        try {
            Object actual = step.run();
            if (Objects.equals(expected, actual)) {
                passed++;
                System.out.println("✅ " + name);
            } else {
                failed++;
                System.out.println("❌ " + name);
                System.out.println("      expected: " + expected);
                System.out.println("      actual:   " + actual);
            }
        } catch (UnsupportedOperationException e) {
            todo++;
            System.out.println("⏳ " + name + "  ->  " + e.getMessage());
        } catch (Exception e) {
            failed++;
            System.out.println("❌ " + name + "  ->  exception: " + e);
        }
    }

    /** Prints a title line before a group of checks. */
    public static void section(String title) {
        System.out.println();
        System.out.println("== " + title + " ==");
    }

    /** Prints the totals. Call it at the end of main(). */
    public static void summary() {
        System.out.println();
        System.out.println("---------------------------------------------");
        System.out.println("passed: " + passed + "   failed: " + failed + "   todo: " + todo);
        if (failed == 0 && todo == 0) {
            System.out.println("🎉 All checks passed. This lesson is done.");
        }
    }

    /** A step that returns a value and is allowed to throw. Used with a lambda: () -> ... */
    @FunctionalInterface
    public interface Step {
        Object run() throws Exception;
    }
}
