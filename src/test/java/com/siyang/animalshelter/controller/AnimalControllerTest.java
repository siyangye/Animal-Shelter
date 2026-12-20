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
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
// TODO(you) 10c-1: start only the web layer, for ONE controller: AnimalController.class
class AnimalControllerTest {

    /** Sends fake HTTP requests. No real server, no port. */
    @Autowired
    MockMvc mockMvc;

    // TODO(you) 10c-2: replace the real AnimalService with a Mockito mock that lives inside the Spring context.
    //   (Boot 4 name: MockitoBean. The old name MockBean was removed.)
    AnimalService animalService;

    /** A ready-made response you can use in your Given parts. */
    static final AnimalResponse KITTY = new AnimalResponse(1L, "Cat", "Kitty", 2, "meow");

    // 10c-3
    @Test
    @DisplayName("GET /api/animals returns a JSON array")
    void findAll() throws Exception {
        // Given: the mock service returns two AnimalResponse objects (KITTY and one more)
        // When:  GET /api/animals
        // Then:  status 200, the JSON array has 2 items ($.length()), and the fields of both items are right
        fail("TODO 10c-3");
    }

    // 10c-4
    @Test
    @DisplayName("GET /api/animals/1 returns 200 and the animal as JSON")
    void findByIdReturns200() throws Exception {
        // Given: animalService.findById(1L) returns KITTY
        // When:  GET /api/animals/1
        // Then:  status 200; $.id, $.species, $.name, $.age, $.sound are right
        fail("TODO 10c-4");
    }

    // 10c-5
    @Test
    @DisplayName("a missing animal becomes 404 with the error JSON")
    void findByIdReturns404() throws Exception {
        // Given: animalService.findById(99L) THROWS new AnimalNotFoundException(99L)   (thenThrow)
        // When:  GET /api/animals/99
        // Then:  status 404; $.status is 404; $.message is "No animal with id 99"
        // Think: the service is a mock. Who turns the exception into JSON? Is that class in this test?
        fail("TODO 10c-5");
    }

    // 10c-6
    @Test
    @DisplayName("POST a valid animal returns 201 and calls the service with the right request")
    void createReturns201() throws Exception {
        // Given: animalService.create(any()) returns KITTY
        // When:  POST /api/animals  with JSON {"species":"Cat","name":"Luna","age":1}  (contentType JSON)
        // Then:  status 201 and $.name is "Kitty" (the mock's answer)
        //        AND verify the service got exactly: new CreateAnimalRequest("Cat", "Luna", 1)
        //        (this proves that Jackson turned the JSON into the right Java object)
        fail("TODO 10c-6");
    }

    // 10c-7
    @Test
    @DisplayName("an invalid body returns 400 and the service is never called")
    void createRejectsInvalidBody() throws Exception {
        // When:  POST /api/animals with JSON {"species":"Cat","name":"","age":-1}
        // Then:  status 400; $.fieldErrors.name and $.fieldErrors.age exist
        //        AND verifyNoInteractions(animalService)   <- the request was stopped at the door
        fail("TODO 10c-7");
    }

    // 10c-8
    @Test
    @DisplayName("JSON that is not JSON returns 400 and the service is never called")
    void createRejectsBrokenJson() throws Exception {
        // When:  POST /api/animals with the content  {not json
        // Then:  status 400 and verifyNoInteractions(animalService)
        fail("TODO 10c-8");
    }

    // 10c-9
    @Test
    @DisplayName("an UnknownSpeciesException from the service becomes 400")
    void createUnknownSpecies() throws Exception {
        // Given: animalService.create(any()) throws new UnknownSpeciesException("Dragon")
        // When:  POST a valid-looking body with species "Dragon"
        // Then:  status 400 and $.message contains "Dragon"
        fail("TODO 10c-9");
    }

    // 10c-10
    @Test
    @DisplayName("GET /api/animals/0 returns 400 and the service is never called")
    void pathVariableMustBePositive() throws Exception {
        // When:  GET /api/animals/0
        // Then:  status 400 and verifyNoInteractions(animalService)
        fail("TODO 10c-10");
    }

    // 10c-11
    @Test
    @DisplayName("PUT sends the id and the body to the service")
    void updateReturns200() throws Exception {
        // Given: animalService.update(eq(1L), any()) returns KITTY      (when you use any(), ALL arguments need a matcher: eq(1L) is one)
        // When:  PUT /api/animals/1 with {"name":"New","age":6}
        // Then:  status 200 AND verify update(1L, new UpdateAnimalRequest("New", 6))
        fail("TODO 10c-11");
    }

    // 10c-12
    @Test
    @DisplayName("DELETE returns 204 with no body and calls the service")
    void deleteReturns204() throws Exception {
        // When:  DELETE /api/animals/1
        // Then:  status 204 AND verify(animalService).delete(1L)
        fail("TODO 10c-12");
    }

    // 10c-13
    @Test
    @DisplayName("an unexpected exception becomes 500 and the secret is NOT in the response")
    void unexpectedErrorIsHidden() throws Exception {
        // Given: animalService.findById(1L) throws new RuntimeException("secret detail: password=hunter2")
        // When:  GET /api/animals/1
        // Then:  status 500; $.message is "Internal server error"; and the response body does not contain "hunter2"
        //        (for the last check: .andExpect(content().string(not(containsString("hunter2")))) - add the import you need)
        fail("TODO 10c-13");
    }

    // 10c-14
    @Test
    @DisplayName("PUT with an invalid body returns 400 and the service is never called")
    void updateRejectsInvalidBody() throws Exception {
        // When:  PUT /api/animals/1 with {"name":"","age":6}
        // Then:  status 400, $.fieldErrors.name exists, and verifyNoInteractions(animalService)
        fail("TODO 10c-14");
    }
}
