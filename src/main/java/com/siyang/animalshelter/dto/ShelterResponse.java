package com.siyang.animalshelter.dto;

import com.siyang.animalshelter.domain.Shelter;

public record ShelterResponse(Long id, String name, int capacity) {

    public static ShelterResponse from(Shelter shelter) {
        return new ShelterResponse(shelter.getId(), shelter.getName(), shelter.getCapacity());
    }
}
