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

    // TODO(you) 9b-3: validate the body here too.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShelterResponse create(@RequestBody CreateShelterRequest request) {
        return shelterService.create(request);
    }

    @GetMapping
    public List<ShelterResponse> findAll() {
        return shelterService.findAll();
    }

    // PUT /api/shelters/{shelterId}/animals/{animalId}，成功返回 200。（这次有两个 @PathVariable）
    @PutMapping("/{shelterId}/animals/{animalId}")
    public AnimalResponse addAnimal(@PathVariable Long shelterId, @PathVariable Long animalId) {
        return shelterService.addAnimal(shelterId, animalId);
    }

    // GET /api/shelters/{shelterId}/animals，成功返回 200。
    @GetMapping("/{shelterId}/animals")
    public List<AnimalResponse> findAnimals(@PathVariable Long shelterId) {
        return shelterService.findAnimals(shelterId);
    }
}
