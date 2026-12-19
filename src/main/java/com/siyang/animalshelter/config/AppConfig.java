package com.siyang.animalshelter.config;

import com.siyang.animalshelter.settings.ShelterProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** A configuration class: it holds @Bean methods. */
@Configuration
@EnableConfigurationProperties(ShelterProperties.class)   // registers ShelterProperties as a bean
public class AppConfig {

    /**
     * Why @Bean and not @Component? java.time.Clock is NOT our class: we cannot put an annotation on it.
     * With @Bean, we write the code that creates the object, and Spring keeps the result as a bean.
     * The bean name is the method name: "clock".
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
