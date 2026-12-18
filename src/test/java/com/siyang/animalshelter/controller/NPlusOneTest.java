package com.siyang.animalshelter.controller;

import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.domain.Cat;
import com.siyang.animalshelter.domain.Vaccine;
import com.siyang.animalshelter.repository.AnimalRepository;
import com.siyang.animalshelter.repository.VaccineRepository;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * "判官"：N+1 问题。这个文件不需要改。
 * 运行：./mvnw test -Dtest=NPlusOneTest
 * 它数一数这个请求一共发了多少条 SQL。
 */
@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureMockMvc
@Transactional
class NPlusOneTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private AnimalRepository animalRepository;
    @Autowired
    private VaccineRepository vaccineRepository;
    @Autowired
    private EntityManager entityManager;

    private Statistics prepare() {
        Vaccine rabies = vaccineRepository.save(new Vaccine("Rabies"));
        for (int i = 1; i <= 5; i++) {
            Animal cat = animalRepository.save(new Cat("Cat" + i, i));
            cat.addVaccine(rabies);
        }
        entityManager.flush();
        entityManager.clear();   // forget the objects: the next reads must come from the database
        Statistics statistics = entityManager.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        return statistics;
    }

    @Test
    @DisplayName("example: the report is correct (this already works)")
    void reportIsCorrect() throws Exception {
        prepare();
        mockMvc.perform(get("/api/animals/vaccine-report"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].vaccines[0]").value("Rabies"));
    }

    @Test
    @DisplayName("4: the report needs only 1 SQL statement (not 1 + N)")
    void noNPlusOne() throws Exception {
        Statistics statistics = prepare();
        mockMvc.perform(get("/api/animals/vaccine-report")).andExpect(status().isOk());
        assertEquals(1, statistics.getPrepareStatementCount(),
                "SQL statements sent: " + statistics.getPrepareStatementCount() + " (1 for animals + 1 per animal = N+1)");
    }
}
