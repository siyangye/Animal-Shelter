package com.siyang.animalshelter.notification;

/** Sends a message to someone. The real sending is simulated: the method only returns what it "sent". */
public interface NotificationService {

    String send(String to, String message);
}
