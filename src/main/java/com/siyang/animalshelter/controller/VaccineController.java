package com.siyang.animalshelter.controller;

import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.CreateVaccineRequest;
import com.siyang.animalshelter.dto.VaccineResponse;
import com.siyang.animalshelter.service.VaccineService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class VaccineController {

    private final VaccineService vaccineService;

    public VaccineController(VaccineService vaccineService) {
        this.vaccineService = vaccineService;
    }

    @PostMapping("/vaccines")
    @ResponseStatus(HttpStatus.CREATED)
    public VaccineResponse create(@RequestBody CreateVaccineRequest request) {
        return vaccineService.create(request);
    }

    // TODO(you) 3c: PUT /api/animals/{animalId}/vaccines/{vaccineId}，成功返回 200。
    //   注意这个 class 的 @RequestMapping 已经是 "/api"
    public AnimalResponse giveVaccine(Long animalId, Long vaccineId) {
        throw new UnsupportedOperationException("TODO 3c");
    }

    // TODO(you) 3d: GET /api/animals/{animalId}/vaccines，成功返回 200。
    public List<VaccineResponse> findVaccines(Long animalId) {
        throw new UnsupportedOperationException("TODO 3d");
    }
}
