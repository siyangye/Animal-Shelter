package com.siyang.animalshelter.repository;

import com.siyang.animalshelter.domain.Cat;
import com.siyang.animalshelter.domain.Dog;
import com.siyang.animalshelter.domain.Shelter;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * "判官"：SQL JOIN、GROUP BY、HAVING。这个文件不需要改。
 * 运行：./mvnw test -Dtest=JoinQueryTest
 *
 * 数据：Happy Paws 有 3 只（2 Cat + 1 Dog），Sunny Home 有 1 只（Cat），Empty Place 有 0 只。另有 1 只没有 shelter 的 Dog。
 */
@SpringBootTest
@Transactional
class JoinQueryTest {

    @Autowired
    private AnimalRepository animalRepository;
    @Autowired
    private ShelterRepository shelterRepository;
    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void data() {
        Shelter happy = new Shelter("Happy Paws", 10);
        happy.addAnimal(new Cat("Kitty", 2));
        happy.addAnimal(new Cat("Luna", 1));
        happy.addAnimal(new Dog("Buddy", 3));
        Shelter sunny = new Shelter("Sunny Home", 10);
        sunny.addAnimal(new Cat("Tom", 4));
        shelterRepository.save(happy);
        shelterRepository.save(sunny);
        shelterRepository.save(new Shelter("Empty Place", 10));
        animalRepository.save(new Dog("Stray", 5));
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @DisplayName("6a: GROUP BY: how many animals of each species")
    void countBySpecies() {
        Map<String, Long> result = animalRepository.countBySpecies().stream()
                .collect(Collectors.toMap(SpeciesCount::getSpecies, SpeciesCount::getTotal));
        assertEquals(Map.of("Cat", 3L, "Dog", 2L), result);
    }

    @Test
    @DisplayName("6b: INNER JOIN + HAVING: shelters with MORE than 1 animal")
    void sheltersWithMoreThan() {
        List<ShelterAnimalCount> result = shelterRepository.sheltersWithMoreThan(1);
        assertEquals(1, result.size());
        assertEquals("Happy Paws", result.get(0).getName());
        assertEquals(3, result.get(0).getTotal());
    }

    @Test
    @DisplayName("6c: LEFT JOIN: every shelter with its animal count, including 0")
    void countAnimalsPerShelter() {
        Map<String, Long> result = shelterRepository.countAnimalsPerShelter().stream()
                .collect(Collectors.toMap(ShelterAnimalCount::getName, ShelterAnimalCount::getTotal));
        assertEquals(Map.of("Happy Paws", 3L, "Sunny Home", 1L, "Empty Place", 0L), result);
    }
}
