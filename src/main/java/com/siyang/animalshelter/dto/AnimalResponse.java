package com.siyang.animalshelter.dto;

import com.siyang.animalshelter.domain.Animal;

/** The JSON that we send back. A DTO: the API shape is separate from the database entity. */
public record AnimalResponse(Long id, String species, String name, int age, String sound) {

    public static AnimalResponse from(Animal animal) {
        return new AnimalResponse(animal.getId(), animal.species(), animal.getName(), animal.getAge(), animal.sound());
    }
}
