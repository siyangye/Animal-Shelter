package com.siyang.animalshelter.dto;

/** The JSON that the client sends to create an animal. species: "Cat", "Dog" or "GuardDog". */
public record CreateAnimalRequest(String species, String name, int age) {
}
