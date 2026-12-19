package com.siyang.animalshelter.component;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

/** DI way 2: SETTER injection. */
@Component
public class CertificateBySetter {

    private AnimalNameFormatter formatter;
    private Clock clock;

    // @Autowired on a setter: after Spring creates the object, it calls this method with the bean.
    @Autowired
    public void setFormatter(AnimalNameFormatter formatter) {
        this.formatter = formatter;
    }

    @Autowired
    public void setClock(Clock clock) {
        this.clock = clock;
    }

    public String certificate(String animalName) {
        return "Adoption certificate: " + formatter.format(animalName) + " (" + LocalDate.now(clock) + ")";
    }
}
