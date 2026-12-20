package com.siyang.animalshelter.controller;

import jakarta.validation.Valid;
import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.CreateAnimalRequest;
import com.siyang.animalshelter.dto.UpdateAnimalRequest;
import com.siyang.animalshelter.service.AnimalService;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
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
@Validated // needed so Spring checks rules on simple parameters such as @PathVariable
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

    /**
     * POST /api/animals -> 201 Created
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnimalResponse create(@Valid @RequestBody CreateAnimalRequest request) {
        return animalService.create(request);
    }

    /** GET /api/animals/{id} -> 200 OK, or 404 if the id does not exist */
    @GetMapping("/{id}")
    // GET needs no @ResponseStatus: the default is 200.
    public AnimalResponse findById(@PathVariable @Positive Long id) {
        return animalService.findById(id);
    }

    /**
     * PUT /api/animals/{id} -> 200 OK, or 404 if the id does not exist
     */
    @PutMapping("/{id}")
    public AnimalResponse update(@PathVariable Long id, @Valid @RequestBody UpdateAnimalRequest request) {
        return animalService.update(id, request);
    }

    /** DELETE /api/animals/{id} -> 204 No Content, or 404 if the id does not exist */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        animalService.delete(id); //no return -void
    }
}
