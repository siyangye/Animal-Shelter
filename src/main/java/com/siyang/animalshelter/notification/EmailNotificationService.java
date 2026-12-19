package com.siyang.animalshelter.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

// There are TWO beans of type NotificationService (email and SMS).
// @Primary makes this one the default: it wins when someone asks for a NotificationService without a name.
@Component
@Primary
public class EmailNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    @Override
    public String send(String to, String message) {
        String sent = "EMAIL to " + to + ": " + message;
        log.info(sent);
        return sent;
    }
}
