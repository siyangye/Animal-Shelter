package com.siyang.animalshelter.service;

import com.siyang.animalshelter.domain.Vaccine;
import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.CreateVaccineRequest;
import com.siyang.animalshelter.dto.VaccineResponse;
import com.siyang.animalshelter.repository.AnimalRepository;
import com.siyang.animalshelter.repository.VaccineRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VaccineService {

    private final VaccineRepository vaccineRepository;
    private final AnimalRepository animalRepository;

    public VaccineService(VaccineRepository vaccineRepository, AnimalRepository animalRepository) {
        this.vaccineRepository = vaccineRepository;
        this.animalRepository = animalRepository;
    }

    public VaccineResponse create(CreateVaccineRequest request) {
        return VaccineResponse.from(vaccineRepository.save(new Vaccine(request.name())));
    }

    /**
     * TODO(you) 3c: 给一只 animal 打一种 vaccine，返回这只 animal 的 DTO。
     *   和 2c 几乎一样：查两个 -> 连起来（用 3b）-> 返回。
     *   animal 不存在 -> AnimalNotFoundException；vaccine 不存在 -> VaccineNotFoundException
     *   别忘了方法上的注解，否则不会 dirty checking。
     */
    public AnimalResponse giveVaccine(Long animalId, Long vaccineId) {
        throw new UnsupportedOperationException("TODO 3c");
    }

    /**
     * TODO(you) 3d: 返回这只 animal 打过的所有 vaccine。
     *   和 2d 几乎一样。animal 不存在 -> AnimalNotFoundException
     */
    public List<VaccineResponse> findVaccines(Long animalId) {
        throw new UnsupportedOperationException("TODO 3d");
    }
}
