package com.siyang.animalshelter.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Stage 4, step 9b: Spring Validation. Run: ./mvnw test -Dtest=ValidationTest */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ValidationTest {

    @Autowired MockMvc mockMvc;

    private String postJson(String url, String json) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
    }

    // ---- 9b-1: CreateAnimalRequest ----

    @Test
    void missingSpeciesReturns400WithFieldError() throws Exception {
        // Before 9b this was a NullPointerException -> 500.
        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kitty\",\"age\":2}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.species").isNotEmpty());
    }

    @Test
    void blankNameReturns400() throws Exception {
        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"species\":\"Cat\",\"name\":\"   \",\"age\":2}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").isNotEmpty());
    }

    @Test
    void nameLongerThan50CharactersReturns400() throws Exception {
        String longName = "x".repeat(51);
        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"species\":\"Cat\",\"name\":\"" + longName + "\",\"age\":2}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").isNotEmpty());
    }

    @Test
    void negativeAgeReturns400() throws Exception {
        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"species\":\"Cat\",\"name\":\"Kitty\",\"age\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.age").isNotEmpty());
    }

    @Test
    void allFieldErrorsAreReportedTogether() throws Exception {
        // The client should fix everything in ONE round trip, not one field per request.
        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"species\":\"\",\"name\":\"\",\"age\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.species").isNotEmpty())
                .andExpect(jsonPath("$.fieldErrors.name").isNotEmpty())
                .andExpect(jsonPath("$.fieldErrors.age").isNotEmpty());
    }

    @Test
    void errorBodyKeepsTheSameShapeAsOtherErrors() throws Exception {
        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kitty\",\"age\":2}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void aValidRequestStillReturns201() throws Exception {
        mockMvc.perform(post("/api/animals").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"species\":\"Cat\",\"name\":\"Kitty\",\"age\":0}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Kitty"));
    }

    // ---- 9b-2: the other request DTOs ----

    @Test
    void blankNameOnUpdateReturns400BeforeTheServiceRuns() throws Exception {
        // Animal 999999 does not exist. If validation runs first we get 400, not 404.
        mockMvc.perform(put("/api/animals/999999").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"age\":3}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").isNotEmpty());
    }

    @Test
    void shelterCapacityBelowOneReturns400() throws Exception {
        mockMvc.perform(post("/api/shelters").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Happy Paws\",\"capacity\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.capacity").isNotEmpty());
    }

    @Test
    void blankShelterNameReturns400() throws Exception {
        mockMvc.perform(post("/api/shelters").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"capacity\":5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").isNotEmpty());
    }

    @Test
    void blankVaccineNameReturns400() throws Exception {
        mockMvc.perform(post("/api/vaccines").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").isNotEmpty());
    }

    // ---- 9b-5 / 9b-6: validating a path variable (needs @Validated) ----

    @Test
    void pathVariableZeroReturns400() throws Exception {
        mockMvc.perform(get("/api/animals/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void negativePathVariableReturns400() throws Exception {
        mockMvc.perform(get("/api/animals/-5"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void aPositiveIdThatDoesNotExistIsStill404() throws Exception {
        // Validation only rejects ids that can NEVER exist. A normal missing id is still "not found".
        mockMvc.perform(get("/api/animals/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void validationErrorsDoNotLeakClassNames() throws Exception {
        String body = postJson("/api/animals", "{\"name\":\"Kitty\",\"age\":2}");
        org.assertj.core.api.Assertions.assertThat(body)
                .doesNotContain("CreateAnimalRequest")
                .doesNotContain("com.siyang");
    }
}
