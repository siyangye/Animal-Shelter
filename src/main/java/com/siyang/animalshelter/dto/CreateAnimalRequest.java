package com.siyang.animalshelter.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;

/**
 * The JSON that the client sends to create an animal. species: "Cat", "Dog" or "GuardDog".
 * The rules are checked only when the controller parameter has @Valid (see 9b-3).
 */
@Validated
public record CreateAnimalRequest(
        @NotBlank String species,
        @NotBlank
        @Size(max = 50) String name,
        @Min(value = 0) int age) {
}
