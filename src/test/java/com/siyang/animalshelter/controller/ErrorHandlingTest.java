package com.siyang.animalshelter.controller;

import com.siyang.animalshelter.domain.Cat;
import com.siyang.animalshelter.domain.Dog;
import com.siyang.animalshelter.domain.Shelter;
import com.siyang.animalshelter.repository.AnimalRepository;
import com.siyang.animalshelter.repository.ShelterRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Stage 4, step 9a: one global exception handler, one error JSON shape. Run: ./mvnw test -Dtest=ErrorHandlingTest */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ErrorHandlingTest {

    @Autowired MockMvc mockMvc;
    @Autowired ShelterRepository shelterRepository;
    @Autowired AnimalRepository animalRepository;

    // ---- 404 ----

    @Test
    void animalNotFoundReturnsErrorJson() throws Exception {
        mockMvc.perform(get("/api/animals/999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("No animal with id 999999"));
    }

    @Test
    void shelterNotFoundReturnsErrorJson() throws Exception {
        mockMvc.perform(get("/api/shelters/999999/animals"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("No shelter with id 999999"));
    }

    @Test
    void vaccineNotFoundReturnsErrorJson() throws Exception {
        Long animalId = animalRepository.save(new Cat("Kitty", 2)).getId();
        mockMvc.perform(put("/api/animals/{a}/vaccines/{v}", animalId, 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No vaccine with id 999999"));
    }

    // ---- 400 ----

    @Test
    void unknownSpeciesReturns400() throws Exception {
        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"species": "Parrot", "name": "Polly", "age": 1}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(containsString("Parrot")));
    }

    // ---- 409 ----

    @Test
    void addingAnimalToAFullShelterReturns409() throws Exception {
        Long shelterId = shelterRepository.save(new Shelter("Tiny", 1)).getId();
        Long catId = animalRepository.save(new Cat("Kitty", 2)).getId();
        Long dogId = animalRepository.save(new Dog("Buddy", 3)).getId();

        mockMvc.perform(put("/api/shelters/{s}/animals/{a}", shelterId, catId)).andExpect(status().isOk());

        mockMvc.perform(put("/api/shelters/{s}/animals/{a}", shelterId, dogId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value(containsString("full")));
    }

    @Test
    void aRejectedAnimalIsNotAddedToTheShelter() throws Exception {
        Long shelterId = shelterRepository.save(new Shelter("Tiny", 1)).getId();
        Long catId = animalRepository.save(new Cat("Kitty", 2)).getId();
        Long dogId = animalRepository.save(new Dog("Buddy", 3)).getId();

        mockMvc.perform(put("/api/shelters/{s}/animals/{a}", shelterId, catId)).andExpect(status().isOk());
        mockMvc.perform(put("/api/shelters/{s}/animals/{a}", shelterId, dogId)).andExpect(status().isConflict());

        mockMvc.perform(get("/api/shelters/{s}/animals", shelterId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    // ---- 500: the safety net ----

    @Test
    void unexpectedErrorReturns500WithoutLeakingDetails() throws Exception {
        mockMvc.perform(get("/test/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Internal server error"))
                .andExpect(content().string(not(containsString("hunter2"))));
    }

    // ---- the safety net must NOT swallow errors that already have a correct status ----

    @Test
    void malformedJsonStillReturns400() throws Exception {
        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON).content("{bad json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownUrlStillReturns404() throws Exception {
        mockMvc.perform(get("/api/does-not-exist")).andExpect(status().isNotFound());
    }

    @Test
    void wrongHttpMethodStillReturns405() throws Exception {
        mockMvc.perform(post("/api/health")).andExpect(status().isMethodNotAllowed());
    }
}
