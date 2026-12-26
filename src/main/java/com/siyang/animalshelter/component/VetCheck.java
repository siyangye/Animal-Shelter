package com.siyang.animalshelter.component;

import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.exception.VetCheckFailedException;
import org.springframework.stereotype.Component;

/** The last step of an approval. It is a separate bean so that a test can make it fail on purpose. */
@Component
public class VetCheck {

    public void check(Animal animal) throws VetCheckFailedException {
        // The real app would call the vet system here. In this exercise every animal passes.
    }
}
