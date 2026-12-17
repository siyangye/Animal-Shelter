package com.siyang.animalshelter.controller;

import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.domain.Cat;
import com.siyang.animalshelter.domain.Dog;
import com.siyang.animalshelter.domain.Vaccine;
import com.siyang.animalshelter.exception.AnimalNotFoundException;
import com.siyang.animalshelter.exception.VaccineNotFoundException;
import com.siyang.animalshelter.repository.AnimalRepository;
import com.siyang.animalshelter.repository.VaccineRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * "判官"：Animal N:M Vaccine。这个文件不需要改。
 * 运行：./mvnw test -Dtest=VaccineApiTest
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class VaccineApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AnimalRepository animalRepository;

    @Autowired
    private VaccineRepository vaccineRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("example: POST /api/vaccines -> 201")
    void createVaccine() throws Exception {
        mockMvc.perform(post("/api/vaccines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Rabies"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    @DisplayName("3a: Animal.vaccines is the owning side, with join table animal_vaccines")
    void owningSide() throws Exception {
        var field = Animal.class.getDeclaredField("vaccines");
        assertNotNull(field.getAnnotation(ManyToMany.class), "missing @ManyToMany");
        JoinTable table = field.getAnnotation(JoinTable.class);
        assertNotNull(table, "missing @JoinTable");
        assertEquals("animal_vaccines", table.name());
        assertEquals("animal_id", table.joinColumns()[0].name());
        assertEquals("vaccine_id", table.inverseJoinColumns()[0].name());
    }

    @Test
    @DisplayName("3a: Vaccine.animals is the inverse side")
    void inverseSide() throws Exception {
        ManyToMany relation = Vaccine.class.getDeclaredField("animals").getAnnotation(ManyToMany.class);
        assertNotNull(relation, "missing @ManyToMany");
        assertEquals("vaccines", relation.mappedBy());
    }

    @Test
    @DisplayName("3b: addVaccine updates both sides")
    void addVaccineBothSides() {
        Animal cat = new Cat("Kitty", 2);
        Vaccine rabies = new Vaccine("Rabies");
        cat.addVaccine(rabies);
        assertTrue(cat.getVaccines().contains(rabies));
        assertTrue(rabies.getAnimals().contains(cat));
    }

    @Test
    @DisplayName("3c: PUT gives the vaccine, and the database remembers it")
    void giveVaccine() throws Exception {
        Animal cat = animalRepository.save(new Cat("Kitty", 2));
        Vaccine rabies = vaccineRepository.save(new Vaccine("Rabies"));

        mockMvc.perform(put("/api/animals/{a}/vaccines/{v}", cat.getId(), rabies.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Kitty"));

        entityManager.flush();
        entityManager.clear();
        assertEquals(1, animalRepository.findById(cat.getId()).orElseThrow().getVaccines().size());
    }

    @Test
    @DisplayName("3c: unknown animal -> 404")
    void animalNotFound() throws Exception {
        Vaccine rabies = vaccineRepository.save(new Vaccine("Rabies"));
        var result = mockMvc.perform(put("/api/animals/{a}/vaccines/{v}", 999999, rabies.getId()))
                .andExpect(status().isNotFound())
                .andReturn();
        assertInstanceOf(AnimalNotFoundException.class, result.getResolvedException());
    }

    @Test
    @DisplayName("3c: unknown vaccine -> 404")
    void vaccineNotFound() throws Exception {
        Animal cat = animalRepository.save(new Cat("Kitty", 2));
        var result = mockMvc.perform(put("/api/animals/{a}/vaccines/{v}", cat.getId(), 999999))
                .andExpect(status().isNotFound())
                .andReturn();
        assertInstanceOf(VaccineNotFoundException.class, result.getResolvedException());
    }

    @Test
    @DisplayName("3d: GET returns only the vaccines of this animal")
    void findVaccines() throws Exception {
        Animal cat = animalRepository.save(new Cat("Kitty", 2));
        Animal dog = animalRepository.save(new Dog("Buddy", 3));
        cat.addVaccine(vaccineRepository.save(new Vaccine("Rabies")));
        dog.addVaccine(vaccineRepository.save(new Vaccine("Distemper")));
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/api/animals/{a}/vaccines", cat.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Rabies"));
    }

    @Test
    @DisplayName("3d: unknown animal -> 404")
    void findVaccinesNotFound() throws Exception {
        var result = mockMvc.perform(get("/api/animals/{a}/vaccines", 999999))
                .andExpect(status().isNotFound())
                .andReturn();
        assertInstanceOf(AnimalNotFoundException.class, result.getResolvedException());
    }
}
