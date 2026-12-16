package com.siyang.animalshelter.repository;

import com.siyang.animalshelter.domain.Shelter;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShelterRepository extends JpaRepository<Shelter, Long> {
}
