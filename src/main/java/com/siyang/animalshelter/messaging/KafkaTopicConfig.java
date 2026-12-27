package com.siyang.animalshelter.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@Profile("kafka")
public class KafkaTopicConfig {

    public static final String ADOPTION_EVENTS = "adoption-events";

    /** Spring creates this topic on the broker at startup, if it does not exist. */
    @Bean
    NewTopic adoptionEventsTopic() {
        return TopicBuilder.name(ADOPTION_EVENTS)
                .partitions(3)   // up to 3 consumers of one group can work at the same time
                .replicas(1)     // we have only one broker
                .build();
    }
}
