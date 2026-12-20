package com.siyang.animalshelter.dto;

/**
 * TODO(you) 9b-2: name -> not blank. capacity -> at least 1 (a shelter with room for 0 animals is useless).
 */
public record CreateShelterRequest(String name, int capacity) {
}
