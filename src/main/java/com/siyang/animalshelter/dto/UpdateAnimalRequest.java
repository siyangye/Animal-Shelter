package com.siyang.animalshelter.dto;

/** The JSON that the client sends to change an animal. No species: a cat cannot become a dog. */
public record UpdateAnimalRequest(String name, int age) {
}
