package com.siyang.animalshelter.notification;

import org.springframework.beans.factory.ObjectProvider;

import java.util.List;

/**
 * Uses ObjectProvider: Spring does not pick a bean at startup. The code asks for beans when it needs them.
 * So the app starts even with 0 or 2 beans and no default. Not a @Component (see AdoptionNotifier).
 */
public class BroadcastNotifier {

    private final ObjectProvider<NotificationService> services; //通过他来查找所有NotificationService类型的bean

    public BroadcastNotifier(ObjectProvider<NotificationService> services) {
        this.services = services;
    }

    /** Sends the message with EVERY NotificationService bean. Returns what each one sent. */
    public List<String> broadcast(String to, String message) {
        // orderedStream() gives ALL NotificationService beans (email and SMS), not just the primary one.
        return services.orderedStream()
                .map(service -> service.send(to, message))
                .toList();
    }

    /** Sends with the default bean. If there is no bean at all, returns "NO NOTIFIER" and does not fail. */
    public String sendOrNothing(String to, String message) {
        // getIfAvailable() returns the default bean (the @Primary one), or null when there is no bean at all.
        NotificationService service = services.getIfAvailable();
        if (service == null) {
            return "NO NOTIFIER";
        }
        return service.send(to, message);
    }
}
