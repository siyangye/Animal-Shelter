package com.siyang.animalshelter.messaging;

/** Something that happened to an adoption. Example: type = "APPROVED". */
public record AdoptionEvent(Long animalId, String type) {
}
