package com.siyang.animalshelter.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** The JSON that the client sends to create a shelter. A shelter needs room for at least 1 animal. */
public record CreateShelterRequest(
        @NotBlank(message = "name must not be blank") String name,
        @Min(value = 1) int capacity) {
}
