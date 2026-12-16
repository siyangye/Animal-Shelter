package com.siyang.animalshelter.repository;

import com.siyang.animalshelter.domain.Animal;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * No code needed. Spring Data JPA writes the implementation at startup.
 * You get: save(), findById(), findAll(), existsById(), deleteById() ...
 * <Animal, Long> = the entity class, and the type of its @Id.
 */
public interface AnimalRepository extends JpaRepository<Animal, Long> {
}
