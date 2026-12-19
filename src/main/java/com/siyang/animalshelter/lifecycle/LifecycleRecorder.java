package com.siyang.animalshelter.lifecycle;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Writes each lifecycle step to the log and keeps it in a list, so a test can check the order. */
public final class LifecycleRecorder {

    private static final List<String> EVENTS = new CopyOnWriteArrayList<>();

    private LifecycleRecorder() {
    }

    public static void record(String event) {
        System.out.println("[lifecycle] " + event);
        EVENTS.add(event);
    }

    public static List<String> events() {
        return List.copyOf(EVENTS);
    }

    public static void clear() {
        EVENTS.clear();
    }
}
