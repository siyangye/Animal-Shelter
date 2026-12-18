package com.siyang.animalshelter.dto;

import java.util.List;

/** One line of the report: an animal and the names of its vaccines. */
public record AnimalVaccineReport(String animal, List<String> vaccines) {
}
