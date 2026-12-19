package com.siyang.animalshelter.settings;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.LocalTime;

/**
 * All "shelter.*" settings in ONE typed object.
 * A record is a good fit: the settings are read once and must not change.
 * @ConfigurationProperties binds every setting that starts with "shelter" into this record.
 * @Validated turns on the checks (like @Min): a wrong value stops the startup.
 * The class is registered in AppConfig with @EnableConfigurationProperties.
 */
@ConfigurationProperties(prefix = "shelter")
@Validated
public record ShelterProperties(
        @Min(1)
        int defaultCapacity,
        int waitlistLimit,
        String contactEmail,
        OpeningHours openingHours) {

    /** The nested setting: shelter.opening-hours.open and shelter.opening-hours.close. */
    public record OpeningHours(LocalTime open, LocalTime close) {
    }
}
