package com.siyang.animalshelter.notification;

/**
 * Uses the DEFAULT NotificationService.
 * It is not a @Component: the test creates it by hand, so the app itself never fails to start.
 */
public class AdoptionNotifier {

    private final NotificationService notificationService;

    public AdoptionNotifier(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public String notifyAdopter(String to, String message) {
        return notificationService.send(to, message);
    }
}
