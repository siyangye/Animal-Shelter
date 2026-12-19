package com.siyang.animalshelter.component;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

/** DI way 1: CONSTRUCTOR injection (the recommended way). */
@Component
public class CertificateByConstructor {

    // make both fields "final".
    private final AnimalNameFormatter formatter;
    private final Clock clock ;

    // Spring uses the only constructor automatically: no annotation is needed.
    public CertificateByConstructor(AnimalNameFormatter formatter, Clock clock) {
        this.formatter = formatter;
        this.clock = clock;
    }

    public String certificate(String animalName) {
        return "Adoption certificate: " + formatter.format(animalName) + " (" + LocalDate.now(clock) + ")";
    }
}
