package com.siyang.animalshelter.messaging;

import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/** The PRODUCER. */
@Component
@Profile("kafka")
public class KafkaAdoptionEventPublisher implements AdoptionEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;   // Spring Boot configures it

    public KafkaAdoptionEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publish(AdoptionEvent event) {
        // TODO(you) K-1: send the event to the topic KafkaTopicConfig.ADOPTION_EVENTS.
        //   key   = the animal id (as a String)
        //   value = the event type
        //   Think first: why is the animal id the key, and not a random value?
        throw new UnsupportedOperationException("TODO K-1");
    }
}
