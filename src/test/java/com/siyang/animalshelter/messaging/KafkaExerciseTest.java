package com.siyang.animalshelter.messaging;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** The judge for TODO K-1 and K-2. */
@Disabled("Stage 10 exercise not done yet. Remove this line when you start the TODOs.")
@SpringBootTest(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
@ActiveProfiles("kafka")
@EmbeddedKafka(partitions = 3, topics = KafkaTopicConfig.ADOPTION_EVENTS)
@DirtiesContext
class KafkaExerciseTest {

    @Autowired
    AdoptionEventPublisher publisher;
    @Autowired
    AdoptionEventListener listener;
    @Autowired
    KafkaTemplate<String, String> kafkaTemplate;

    @Value("${spring.embedded.kafka.brokers}")
    String brokers;

    @Test
    void k1_sameAnimalGoesToTheSamePartitionInOrder() {
        publisher.publish(new AdoptionEvent(42L, "SUBMITTED"));
        publisher.publish(new AdoptionEvent(42L, "APPROVED"));

        List<ConsumerRecord<String, String>> records = KafkaSetupTest.readAll(brokers).stream()
                .filter(r -> "42".equals(r.key()))
                .toList();

        assertThat(records).extracting(ConsumerRecord::value).containsExactly("SUBMITTED", "APPROVED");
        assertThat(records).extracting(ConsumerRecord::partition).containsOnly(records.get(0).partition());
    }

    @Test
    void k2_listenerReceivesTheEvent() throws Exception {
        // sends directly, so this test does not depend on K-1
        kafkaTemplate.send(KafkaTopicConfig.ADOPTION_EVENTS, "7", "APPROVED").get();

        long end = System.currentTimeMillis() + Duration.ofSeconds(10).toMillis();
        while (!listener.getReceived().contains("7:APPROVED") && System.currentTimeMillis() < end) {
            Thread.sleep(100);
        }

        assertThat(listener.getReceived()).contains("7:APPROVED");
    }
}
