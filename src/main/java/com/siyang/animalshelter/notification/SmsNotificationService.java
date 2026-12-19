package com.siyang.animalshelter.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

// The bean name is "smsNotificationService" (class name, first letter lower case).
@Component
public class SmsNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(SmsNotificationService.class);

    @Override
    public String send(String to, String message) {
        String sent = "SMS to " + to + ": " + message;
        log.info(sent);
        return sent;
    }
}
