package com.siyang.animalshelter.controller;

import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.CreateAnimalRequest;
import com.siyang.animalshelter.dto.UpdateAnimalRequest;
import com.siyang.animalshelter.exception.AnimalNotFoundException;
import com.siyang.animalshelter.exception.UnknownSpeciesException;
import com.siyang.animalshelter.service.AnimalService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Stage 5, step 10c: a CONTROLLER test with @WebMvcTest.
 * Run: ./mvnw test -Dtest=AnimalControllerTest
 *
 * @WebMvcTest starts only the web layer: AnimalController, the JSON converter, the validation,
 * and GlobalExceptionHandler. It does NOT start services, repositories or the database.
 * So AnimalService does not exist in this test. We put a mock in its place.
 *
 * What this test checks: the HTTP layer only.
 *   - URL and HTTP method -> the right service method is called with the right arguments
 *   - the status code and the JSON that go back to the client
 *   - bad input is stopped BEFORE the service is called
 * What it does NOT check: business rules (that is AnimalServiceTest) or the database (that is AnimalApiTest).
 *
 * YOU write the tests. Replace each fail(...) line. All imports are ready.
 * Later I will break AnimalController and GlobalExceptionHandler on purpose. Your tests must go red for every break.
 */
@WebMvcTest(AnimalController.class)
class AnimalControllerTest {

    /** Sends fake HTTP requests. No real server, no port. */
    @Autowired
    MockMvc mockMvc;

    /** A Mockito mock that lives inside the Spring context. It replaces the real service. */
    @MockitoBean
    AnimalService animalService;

    /** A ready-made response you can use in your Given parts. */
    static final AnimalResponse KITTY = new AnimalResponse(1L, "Cat", "Kitty", 2, "meow");

    // 10c-3
    @Test
    @DisplayName("GET /api/animals returns a JSON array")
    void findAll() throws Exception {
        when(animalService.findAll()).thenReturn(List.of(KITTY, new AnimalResponse(2L, "Dog", "Rex", 3, "woof")));

        mockMvc.perform(get("/api/animals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Kitty"))
                .andExpect(jsonPath("$[0].species").value("Cat"))
                .andExpect(jsonPath("$[1].name").value("Rex"))
                .andExpect(jsonPath("$[1].sound").value("woof"));
    }

    // 10c-4
    @Test
    @DisplayName("GET /api/animals/1 returns 200 and the animal as JSON")
    void findByIdReturns200() throws Exception {
        when(animalService.findById(1L)).thenReturn(KITTY);

        mockMvc.perform(get("/api/animals/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.species").value("Cat"))
                .andExpect(jsonPath("$.name").value("Kitty"))
                .andExpect(jsonPath("$.age").value(2))
                .andExpect(jsonPath("$.sound").value("meow"));
    }

    // 10c-5
    @Test
    @DisplayName("a missing animal becomes 404 with the error JSON")
    void findByIdReturns404() throws Exception {
        when(animalService.findById(99L)).thenThrow(new AnimalNotFoundException(99L));

        // The service is a mock, but GlobalExceptionHandler is real: @WebMvcTest loads it.
        mockMvc.perform(get("/api/animals/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("No animal with id 99"));
    }

    // 10c-6
    @Test
    @DisplayName("POST a valid animal returns 201 and calls the service with the right request")
    void createReturns201() throws Exception {
        when(animalService.create(any())).thenReturn(KITTY);

        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"species\":\"Cat\",\"name\":\"Luna\",\"age\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Kitty"));

        // Jackson turned the JSON into the right Java object (records have equals)
        verify(animalService).create(new CreateAnimalRequest("Cat", "Luna", 1));
    }

    // 10c-7
    @Test
    @DisplayName("an invalid body returns 400 and the service is never called")
    void createRejectsInvalidBody() throws Exception {
        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"species\":\"Cat\",\"name\":\"\",\"age\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.age").exists());

        verifyNoInteractions(animalService);
    }

    // 10c-8
    @Test
    @DisplayName("JSON that is not JSON returns 400 and the service is never called")
    void createRejectsBrokenJson() throws Exception {
        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON)
                        .content("{not json"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(animalService);
    }

    // 10c-9
    @Test
    @DisplayName("an UnknownSpeciesException from the service becomes 400")
    void createUnknownSpecies() throws Exception {
        when(animalService.create(any())).thenThrow(new UnknownSpeciesException("Dragon"));

        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"species\":\"Dragon\",\"name\":\"Smaug\",\"age\":100}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Dragon")));
    }

    // 10c-10
    @Test
    @DisplayName("GET /api/animals/0 returns 400 and the service is never called")
    void pathVariableMustBePositive() throws Exception {
        mockMvc.perform(get("/api/animals/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(animalService);
    }

    // 10c-11
    @Test
    @DisplayName("PUT sends the id and the body to the service")
    void updateReturns200() throws Exception {
        when(animalService.update(eq(1L), any())).thenReturn(KITTY);

        mockMvc.perform(put("/api/animals/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"New\",\"age\":6}"))
                .andExpect(status().isOk());

        verify(animalService).update(1L, new UpdateAnimalRequest("New", 6));
    }

    // 10c-12
    @Test
    @DisplayName("DELETE returns 204 with no body and calls the service")
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/animals/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(animalService).delete(1L);
    }

    // 10c-13
    @Test
    @DisplayName("an unexpected exception becomes 500 and the secret is NOT in the response")
    void unexpectedErrorIsHidden() throws Exception {
        when(animalService.findById(1L)).thenThrow(new RuntimeException("secret detail: password=hunter2"));

        mockMvc.perform(get("/api/animals/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Internal server error"))
                .andExpect(content().string(not(containsString("hunter2"))));
    }

    // 10c-14
    @Test
    @DisplayName("PUT with an invalid body returns 400 and the service is never called")
    void updateRejectsInvalidBody() throws Exception {
        mockMvc.perform(put("/api/animals/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"age\":6}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists());

        verifyNoInteractions(animalService);
    }
}
