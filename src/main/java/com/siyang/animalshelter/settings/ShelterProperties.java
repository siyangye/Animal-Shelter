package com.siyang.animalshelter.settings;

import java.time.LocalTime;

/**
 * All "shelter.*" settings in ONE typed object.
 * A record is a good fit: the settings are read once and must not change.
 */
// TODO(you) 8b-2: bind this record to the settings that start with "shelter". Three annotations are needed:
//   - the one that binds a prefix to a class (prefix = "shelter")
//   - the one that turns on validation of the values
//   - then, in AppConfig, one more annotation that REGISTERS this class (so Spring creates it).
public record ShelterProperties(
        // TODO(you) 8b-3: the value must be at least 1 (a validation annotation). A capacity of 0 or less must stop the startup.
        int defaultCapacity,
        int waitlistLimit,
        String contactEmail,
        OpeningHours openingHours) {

    /** The nested setting: shelter.opening-hours.open and shelter.opening-hours.close. */
    public record OpeningHours(LocalTime open, LocalTime close) {
    }
}
