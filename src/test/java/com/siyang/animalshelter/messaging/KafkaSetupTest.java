package com.siyang.animalshelter.messaging;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks that the Kafka SETUP works. It does not depend on your TODOs. */
@SpringBootTest(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
@ActiveProfiles("kafka")
@EmbeddedKafka(partitions = 3, topics = KafkaTopicConfig.ADOPTION_EVENTS)
@DirtiesContext
class KafkaSetupTest {

    @Autowired
    KafkaTemplate<String, String> kafkaTemplate;

    @Value("${spring.embedded.kafka.brokers}")
    String brokers;

    @Test
    void aMessageGoesThroughTheBroker() throws Exception {
        kafkaTemplate.send(KafkaTopicConfig.ADOPTION_EVENTS, "1", "PING").get();

        List<ConsumerRecord<String, String>> records = readAll(brokers);

        assertThat(records).anyMatch(r -> r.key().equals("1") && r.value().equals("PING"));
    }

    /** A plain consumer in its own group, so it gets every message of the topic. */
    static List<ConsumerRecord<String, String>> readAll(String brokers) {
        Map<String, Object> config = Map.of(
                "bootstrap.servers", brokers,
                "group.id", "test-" + System.nanoTime(),
                "auto.offset.reset", "earliest");
        List<ConsumerRecord<String, String>> result = new ArrayList<>();
        try (var consumer = new KafkaConsumer<>(config, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of(KafkaTopicConfig.ADOPTION_EVENTS));
            long end = System.currentTimeMillis() + 5_000;
            while (System.currentTimeMillis() < end) {
                consumer.poll(Duration.ofMillis(200)).forEach(result::add);
            }
        }
        return result;
    }
}
