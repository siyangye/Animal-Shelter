package com.siyang.animalshelter.controller;

import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.CreateShelterRequest;
import com.siyang.animalshelter.dto.ShelterResponse;
import com.siyang.animalshelter.service.ShelterService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shelters")
public class ShelterController {

    private final ShelterService shelterService;

    public ShelterController(ShelterService shelterService) {
        this.shelterService = shelterService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShelterResponse create(@RequestBody CreateShelterRequest request) {
        return shelterService.create(request);
    }

    @GetMapping
    public List<ShelterResponse> findAll() {
        return shelterService.findAll();
    }

    // TODO(you) 2c: PUT /api/shelters/{shelterId}/animals/{animalId}，成功返回 200。（这次有两个 @PathVariable）
    public AnimalResponse addAnimal(Long shelterId, Long animalId) {
        throw new UnsupportedOperationException("TODO 2c");
    }

    // TODO(you) 2d: GET /api/shelters/{shelterId}/animals，成功返回 200。
    public List<AnimalResponse> findAnimals(Long shelterId) {
        throw new UnsupportedOperationException("TODO 2d");
    }
}
