package com.siyang.animalshelter.component;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

/** DI way 2: SETTER injection. */
@Component
public class CertificateBySetter {

    private AnimalNameFormatter formatter;
    private Clock clock;

    // TODO(you) 7b-2: save the parameter in the field AND tell Spring to call this setter (one annotation).
    public void setFormatter(AnimalNameFormatter formatter) {
    }

    // TODO(you) 7b-2: same for the clock.
    public void setClock(Clock clock) {
    }

    public String certificate(String animalName) {
        return "Adoption certificate: " + formatter.format(animalName) + " (" + LocalDate.now(clock) + ")";
    }
}
