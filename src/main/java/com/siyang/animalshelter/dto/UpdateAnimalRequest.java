package com.siyang.animalshelter.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 *  The JSON that the client sends to change an animal. No species: a cat cannot become a dog. */
public record UpdateAnimalRequest(
        @NotBlank
        @Size(max = 50) String name,
        @Min(value = 0) int age) {
}
