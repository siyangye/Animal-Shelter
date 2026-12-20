package com.siyang.animalshelter.controller;

import jakarta.validation.Valid;
import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.AnimalVaccineReport;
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
    public VaccineResponse create(@Valid @RequestBody CreateVaccineRequest request) { //@Valid: 告诉 Spring:"在调用这个方法之前,先检查 request 对象上的验证注解 (@NotBlank、@Min 等)
        return vaccineService.create(request);
    }

    /** GET /api/animals/vaccine-report -> every animal with its vaccine names (used to see the N+1 problem) */
    @GetMapping("/animals/vaccine-report")
    public List<AnimalVaccineReport> report() {
        return vaccineService.report();
    }

    /** PUT /api/animals/{animalId}/vaccines/{vaccineId} -> 200 OK, or 404 if an id does not exist */
    @PutMapping("/animals/{animalId}/vaccines/{vaccineId}")
    public AnimalResponse giveVaccine(@PathVariable Long animalId, @PathVariable Long vaccineId) {
        return vaccineService.giveVaccine(animalId,vaccineId);
    }

    /** GET /api/animals/{animalId}/vaccines -> 200 OK, or 404 if the animal does not exist */
    @GetMapping("/animals/{animalId}/vaccines")
    public List<VaccineResponse> findVaccines(@PathVariable Long animalId) {
        return vaccineService.findVaccines(animalId);
    }
}
