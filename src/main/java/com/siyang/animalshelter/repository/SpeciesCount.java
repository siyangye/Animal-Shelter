package com.siyang.animalshelter.repository;

/** One row of a query result: a species and how many animals it has. Spring Data fills it from the column aliases. */
public interface SpeciesCount {
    String getSpecies();   // column alias: species

    long getTotal();       // column alias: total
}
