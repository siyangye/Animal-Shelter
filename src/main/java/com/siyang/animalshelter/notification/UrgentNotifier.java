package com.siyang.animalshelter.notification;

import org.springframework.beans.factory.annotation.Qualifier;

/** Must always use SMS, even when another service is the default. Not a @Component (see AdoptionNotifier). */
public class UrgentNotifier {

    private final NotificationService notificationService;

    // @Qualifier picks one bean by its name. It beats @Primary, because here we name the exact bean we want.
    public UrgentNotifier(@Qualifier("smsNotificationService") NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public String notifyUrgent(String to, String message) {
        return notificationService.send(to, message);
    }
}
