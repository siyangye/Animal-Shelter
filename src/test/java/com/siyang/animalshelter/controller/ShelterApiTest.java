package com.siyang.animalshelter.controller;

import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.domain.Cat;
import com.siyang.animalshelter.domain.Dog;
import com.siyang.animalshelter.domain.Shelter;
import com.siyang.animalshelter.exception.AnimalNotFoundException;
import com.siyang.animalshelter.exception.ShelterNotFoundException;
import com.siyang.animalshelter.repository.AnimalRepository;
import com.siyang.animalshelter.repository.ShelterRepository;
import jakarta.persistence.CascadeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * "判官"：Shelter 1:N Animal。这个文件不需要改。
 * 运行：./mvnw test -Dtest=ShelterApiTest
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ShelterApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private AnimalRepository animalRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("example: POST /api/shelters -> 201")
    void createShelter() throws Exception {
        mockMvc.perform(post("/api/shelters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Happy Paws", "capacity": 10}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    @DisplayName("2a: Animal.shelter is @ManyToOne(LAZY) with column shelter_id")
    void manyToOne() throws Exception {
        var field = Animal.class.getDeclaredField("shelter");
        ManyToOne relation = field.getAnnotation(ManyToOne.class);
        assertNotNull(relation, "missing @ManyToOne");
        assertEquals(FetchType.LAZY, relation.fetch());
        assertNotNull(field.getAnnotation(JoinColumn.class), "missing @JoinColumn");
        assertEquals("shelter_id", field.getAnnotation(JoinColumn.class).name());
    }

    @Test
    @DisplayName("2a: Shelter.animals is @OneToMany(mappedBy, cascade)")
    void oneToMany() throws Exception {
        OneToMany relation = Shelter.class.getDeclaredField("animals").getAnnotation(OneToMany.class);
        assertNotNull(relation, "missing @OneToMany");
        assertEquals("shelter", relation.mappedBy());
        assertEquals(Set.of(CascadeType.PERSIST, CascadeType.MERGE), Set.of(relation.cascade()));
    }

    @Test
    @DisplayName("2b: addAnimal updates both sides")
    void addAnimalBothSides() {
        Shelter shelter = new Shelter("Happy Paws", 10);
        Animal cat = new Cat("Kitty", 2);
        shelter.addAnimal(cat);
        assertTrue(shelter.getAnimals().contains(cat));
        assertSame(shelter, cat.getShelter());
    }

    @Test
    @DisplayName("2c: PUT puts the animal in the shelter, and the database remembers it")
    void addAnimalToShelter() throws Exception {
        Shelter shelter = shelterRepository.save(new Shelter("Happy Paws", 10));
        Animal cat = animalRepository.save(new Cat("Kitty", 2));

        mockMvc.perform(put("/api/shelters/{s}/animals/{a}", shelter.getId(), cat.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Kitty"));

        entityManager.flush();   // send the changes to the database
        entityManager.clear();   // forget the Java objects, so the next read comes from the database
        Animal reloaded = animalRepository.findById(cat.getId()).orElseThrow();
        assertNotNull(reloaded.getShelter());
        assertEquals(shelter.getId(), reloaded.getShelter().getId());
    }

    @Test
    @DisplayName("2c: unknown shelter -> 404")
    void shelterNotFound() throws Exception {
        Animal cat = animalRepository.save(new Cat("Kitty", 2));
        var result = mockMvc.perform(put("/api/shelters/{s}/animals/{a}", 999999, cat.getId()))
                .andExpect(status().isNotFound())
                .andReturn();
        assertInstanceOf(ShelterNotFoundException.class, result.getResolvedException());
    }

    @Test
    @DisplayName("2c: unknown animal -> 404")
    void animalNotFound() throws Exception {
        Shelter shelter = shelterRepository.save(new Shelter("Happy Paws", 10));
        var result = mockMvc.perform(put("/api/shelters/{s}/animals/{a}", shelter.getId(), 999999))
                .andExpect(status().isNotFound())
                .andReturn();
        assertInstanceOf(AnimalNotFoundException.class, result.getResolvedException());
    }

    @Test
    @DisplayName("2d: GET returns only the animals of this shelter")
    void findAnimals() throws Exception {
        Shelter shelter = new Shelter("Happy Paws", 10);
        shelter.addAnimal(new Cat("Kitty", 2));
        shelterRepository.save(shelter);              // cascade saves Kitty too
        animalRepository.save(new Dog("Buddy", 3));   // Buddy has no shelter
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/api/shelters/{s}/animals", shelter.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Kitty"));
    }

    @Test
    @DisplayName("2d: unknown shelter -> 404")
    void findAnimalsNotFound() throws Exception {
        var result = mockMvc.perform(get("/api/shelters/{s}/animals", 999999))
                .andExpect(status().isNotFound())
                .andReturn();
        assertInstanceOf(ShelterNotFoundException.class, result.getResolvedException());
    }
}
