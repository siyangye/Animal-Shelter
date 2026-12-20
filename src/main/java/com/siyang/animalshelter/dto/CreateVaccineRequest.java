package com.siyang.animalshelter.dto;

import jakarta.validation.constraints.NotBlank;

/** The JSON that the client sends to create a vaccine. */
public record CreateVaccineRequest(@NotBlank(message = "name must not be blank") String name) {
}
