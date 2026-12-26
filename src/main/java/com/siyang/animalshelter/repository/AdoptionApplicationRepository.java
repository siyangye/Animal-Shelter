package com.siyang.animalshelter.repository;

import com.siyang.animalshelter.domain.AdoptionApplication;
import com.siyang.animalshelter.domain.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdoptionApplicationRepository extends JpaRepository<AdoptionApplication, Long> {

    /** All applications for one animal that have this status. Spring Data builds the query from the name. */
    List<AdoptionApplication> findByAnimalIdAndStatus(Long animalId, ApplicationStatus status);
}
