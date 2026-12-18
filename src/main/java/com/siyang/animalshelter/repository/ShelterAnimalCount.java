package com.siyang.animalshelter.repository;

/** One row of a query result: a shelter name and how many animals it has. */
public interface ShelterAnimalCount {
    String getName();      // alias: name

    long getTotal();       // alias: total
}
