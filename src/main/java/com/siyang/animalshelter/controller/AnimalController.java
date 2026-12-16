package com.siyang.animalshelter.controller;

import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.CreateAnimalRequest;
import com.siyang.animalshelter.dto.UpdateAnimalRequest;
import com.siyang.animalshelter.service.AnimalService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnimalResponse create(@RequestBody CreateAnimalRequest request) {
        return animalService.create(request);
    }

    // TODO(you) 1b: GET /api/animals/{id}，成功返回 200。
    @GetMapping("/{id}")
    // get method无需制定 response status, by default return 200.
    public AnimalResponse findById(@PathVariable Long id) {
        return animalService.findById(id);
    }

    // TODO(you) 1c: PUT /api/animals/{id}，成功返回 200。
    @PutMapping("/{id}")
    public AnimalResponse update(@PathVariable Long id, @RequestBody UpdateAnimalRequest request) {
        return animalService.update(id, request);
    }

    // TODO(you) 1d: DELETE /api/animals/{id}，成功返回 204 No Content。
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        animalService.delete(id); //no return -void
    }
}
