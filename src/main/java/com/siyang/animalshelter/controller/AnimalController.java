package com.siyang.animalshelter.controller;

import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.CreateAnimalRequest;
import com.siyang.animalshelter.dto.UpdateAnimalRequest;
import com.siyang.animalshelter.service.AnimalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * HTTP layer. It only translates HTTP <-> Java and calls the service.
 *
 * 常用注解：
 *   @GetMapping / @PostMapping / @PutMapping / @DeleteMapping   HTTP method + 路径
 *   @PathVariable                 从 URL 里取值：/api/animals/5 -> id = 5
 *   @RequestBody                  把请求的 JSON 转成 Java 对象
 *   @ResponseStatus(HttpStatus.X) 指定成功时的状态码（默认 200）
 */
@RestController
@RequestMapping("/api/animals")
public class AnimalController {

    private final AnimalService animalService;

    public AnimalController(AnimalService animalService) {
        this.animalService = animalService;
    }

    /** EXAMPLE (done for you): GET /api/animals */
    @GetMapping
    public List<AnimalResponse> findAll() {
        return animalService.findAll();
    }

    // TODO(you) 1a: POST /api/animals，成功返回 201 Created。  加注解 + 1 行代码
    public AnimalResponse create(CreateAnimalRequest request) {

        throw new UnsupportedOperationException("TODO 1a");
    }

    // TODO(you) 1b: GET /api/animals/{id}，成功返回 200。
    public AnimalResponse findById(Long id) {
        throw new UnsupportedOperationException("TODO 1b");
    }

    // TODO(you) 1c: PUT /api/animals/{id}，成功返回 200。
    public AnimalResponse update(Long id, UpdateAnimalRequest request) {
        throw new UnsupportedOperationException("TODO 1c");
    }

    // TODO(you) 1d: DELETE /api/animals/{id}，成功返回 204 No Content。
    public void delete(Long id) {
        throw new UnsupportedOperationException("TODO 1d");
    }
}
