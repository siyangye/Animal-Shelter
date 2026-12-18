package com.siyang.animalshelter.service;

import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.domain.Cat;
import com.siyang.animalshelter.domain.Vaccine;
import com.siyang.animalshelter.repository.AnimalRepository;
import com.siyang.animalshelter.repository.VaccineRepository;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * "判官"：LazyInitializationException。这个文件不需要改。
 * 运行：./mvnw test -Dtest=LazyInitTest
 *
 * 注意：这个 class【没有】@Transactional，所以每个调用都自己开、自己关 transaction，
 * 和真实的 service 被调用时一样。
 */
@SpringBootTest
class LazyInitTest {

    @Autowired
    private AnimalRepository animalRepository;
    @Autowired
    private VaccineRepository vaccineRepository;
    @Autowired
    private VaccineService vaccineService;
    @Autowired
    private TransactionTemplate transactionTemplate;

    private Long animalId;

    @BeforeEach
    void setUp() {
        animalId = transactionTemplate.execute(status -> {
            Animal cat = animalRepository.save(new Cat("Kitty", 2));
            cat.addVaccine(vaccineRepository.save(new Vaccine("Rabies")));
            return cat.getId();
        });
    }

    @AfterEach
    void cleanUp() {
        animalRepository.deleteAll();
        vaccineRepository.deleteAll();
    }

    @Test
    @DisplayName("example: the exception, reproduced (this passes: it proves the problem exists)")
    void reproduce() {
        Animal animal = animalRepository.findById(animalId).orElseThrow();   // the transaction is already closed here
        assertThrows(LazyInitializationException.class, () -> animal.getVaccines().size());
    }

    @Test
    @DisplayName("5b: countVaccines works when the service method has a transaction")
    void countVaccines() {
        assertEquals(1, vaccineService.countVaccines(animalId));
    }
}
