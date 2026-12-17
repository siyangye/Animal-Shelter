package com.siyang.animalshelter.dto;

import com.siyang.animalshelter.domain.Vaccine;

public record VaccineResponse(Long id, String name) {

    public static VaccineResponse from(Vaccine vaccine) {
        return new VaccineResponse(vaccine.getId(), vaccine.getName());
    }
}
