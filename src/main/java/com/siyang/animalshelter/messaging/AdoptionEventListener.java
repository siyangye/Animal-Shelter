package com.siyang.animalshelter.messaging;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** The CONSUMER. */
@Component
@Profile("kafka")
public class AdoptionEventListener {

    private static final Logger log = LoggerFactory.getLogger(AdoptionEventListener.class);

    private final List<String> received = new CopyOnWriteArrayList<>();   // the test reads this list

    @KafkaListener(topics = KafkaTopicConfig.ADOPTION_EVENTS)
    public void onEvent(ConsumerRecord<String, String> record) {
        // TODO(you) K-2:
        //   1. log the partition, offset, key and value of the record
        //   2. add record.key() + ":" + record.value() to "received"
    }

    public List<String> getReceived() {
        return received;
    }
}
