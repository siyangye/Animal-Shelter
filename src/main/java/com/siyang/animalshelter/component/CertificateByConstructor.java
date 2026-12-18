package com.siyang.animalshelter.component;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

/** DI way 1: CONSTRUCTOR injection (the recommended way). */
@Component
public class CertificateByConstructor {

    // TODO(you) 7b-1: make both fields "final".
    private AnimalNameFormatter formatter;
    private Clock clock ;

    // Spring uses the only constructor automatically: no annotation is needed.
    public CertificateByConstructor(AnimalNameFormatter formatter, Clock clock) {
        // TODO(you) 7b-1: save the two parameters into the fields.
    }

    public String certificate(String animalName) {
        return "Adoption certificate: " + formatter.format(animalName) + " (" + LocalDate.now(clock) + ")";
    }
}
