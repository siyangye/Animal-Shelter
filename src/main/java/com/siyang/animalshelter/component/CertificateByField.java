package com.siyang.animalshelter.component;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

/** DI way 3: FIELD injection (common in old code, not recommended). */
@Component
public class CertificateByField {

    // @Autowired on a field: Spring sets the private field directly (with reflection).
    // There is no constructor and no setter, so these fields cannot be final.
    @Autowired
    private AnimalNameFormatter formatter;
    @Autowired
    private Clock clock;

    public String certificate(String animalName) {
        return "Adoption certificate: " + formatter.format(animalName) + " (" + LocalDate.now(clock) + ")";
    }
}
