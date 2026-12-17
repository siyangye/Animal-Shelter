package com.siyang.animalshelter.repository;

import com.siyang.animalshelter.domain.Vaccine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VaccineRepository extends JpaRepository<Vaccine, Long> {
}
