package com.siyang.animalshelter.controller;

import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.domain.Cat;
import com.siyang.animalshelter.domain.Dog;
import com.siyang.animalshelter.repository.AnimalRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 阶段 ① 第一步的"判官"。这个文件不需要改（阶段 ⑤ 再学怎么写测试）。
 * 运行：./mvnw test -Dtest=AnimalApiTest
 * 全部变绿 = /api/animals 的 CRUD（创建 / 查询 / 修改 / 删除）都正常。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional // every test rolls back its data
class AnimalApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AnimalRepository animalRepository;

    @Test
    @DisplayName("example: GET /api/animals returns the saved animals")
    void findAll() throws Exception {
        animalRepository.save(new Cat("Kitty", 2));

        mockMvc.perform(get("/api/animals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Kitty"));
    }

    @Test
    @DisplayName("1a: POST creates a Cat -> 201")
    void createCat() throws Exception {
        mockMvc.perform(post("/api/animals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"species": "Cat", "name": "Luna", "age": 1}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.species").value("Cat"))
                .andExpect(jsonPath("$.sound").value("meow"));
    }

    @Test
    @DisplayName("1a: POST creates a GuardDog -> 201")
    void createGuardDog() throws Exception {
        mockMvc.perform(post("/api/animals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"species": "GuardDog", "name": "Rex", "age": 5}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.species").value("GuardDog"))
                .andExpect(jsonPath("$.sound").value("woof"));
    }

    @Test
    @DisplayName("1b: GET by id -> 200")
    void findById() throws Exception {
        Animal buddy = animalRepository.save(new Dog("Buddy", 3));

        mockMvc.perform(get("/api/animals/{id}", buddy.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Buddy"));
    }

    @Test
    @DisplayName("1b: GET unknown id -> 404")
    void findByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/animals/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("1c: PUT changes name and age -> 200")
    void update() throws Exception {
        Animal kitty = animalRepository.save(new Cat("Kitty", 2));

        mockMvc.perform(put("/api/animals/{id}", kitty.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Kitty II", "age": 3}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Kitty II"))
                .andExpect(jsonPath("$.age").value(3));
    }

    @Test
    @DisplayName("1c: PUT unknown id -> 404")
    void updateNotFound() throws Exception {
        mockMvc.perform(put("/api/animals/{id}", 999999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Ghost", "age": 3}"""))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("1d: DELETE -> 204, and the row is gone")
    void deleteAnimal() throws Exception {
        Animal kitty = animalRepository.save(new Cat("Kitty", 2));

        mockMvc.perform(delete("/api/animals/{id}", kitty.getId()))
                .andExpect(status().isNoContent());
        assertFalse(animalRepository.existsById(kitty.getId()));
    }

    @Test
    @DisplayName("1d: DELETE unknown id -> 404")
    void deleteNotFound() throws Exception {
        mockMvc.perform(delete("/api/animals/{id}", 999999))
                .andExpect(status().isNotFound());
    }
}
