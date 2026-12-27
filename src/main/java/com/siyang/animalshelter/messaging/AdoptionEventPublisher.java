package com.siyang.animalshelter.messaging;

/** The business code depends on this interface only. It does not know about Kafka. */
public interface AdoptionEventPublisher {

    void publish(AdoptionEvent event);
}
