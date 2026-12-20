package com.siyang.animalshelter.dto;

/**
 * The JSON that the client sends to create an animal. species: "Cat", "Dog" or "GuardDog".
 *
 * TODO(you) 9b-1: add validation annotations. Put each one in front of its component, and add message = "..."
 *   species -> must not be blank
 *   name    -> must not be blank, and at most 50 characters
 *   age     -> 0 or more
 * (jakarta.validation.constraints.*; the starter is already in pom.xml)
 */
public record CreateAnimalRequest(String species, String name, int age) {
}
