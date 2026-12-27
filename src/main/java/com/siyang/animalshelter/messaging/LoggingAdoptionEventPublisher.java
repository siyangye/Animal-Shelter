package com.siyang.animalshelter.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Used when the "kafka" profile is NOT active, so the app runs without a broker. */
@Component
@Profile("!kafka")
public class LoggingAdoptionEventPublisher implements AdoptionEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LoggingAdoptionEventPublisher.class);

    @Override
    public void publish(AdoptionEvent event) {
        log.info("Adoption event (no Kafka): {}", event);
    }
}
