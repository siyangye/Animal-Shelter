package com.siyang.animalshelter.component;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

/** DI way 3: FIELD injection (common in old code, not recommended). */
@Component
public class CertificateByField {

    // TODO(you) 7b-3: put the injection annotation on each field. No constructor, no setter.
    private AnimalNameFormatter formatter;
    private Clock clock;

    public String certificate(String animalName) {
        return "Adoption certificate: " + formatter.format(animalName) + " (" + LocalDate.now(clock) + ")";
    }
}
