package com.siyang.animalshelter.dto;

/**
 * The JSON that the client sends to change an animal. No species: a cat cannot become a dog.
 *
 * TODO(you) 9b-2: name -> not blank, at most 50 characters. age -> 0 or more. (Same rules as CreateAnimalRequest.)
 */
public record UpdateAnimalRequest(String name, int age) {
}
