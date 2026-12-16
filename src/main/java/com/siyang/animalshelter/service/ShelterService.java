package com.siyang.animalshelter.service;

import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.domain.Shelter;
import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.CreateShelterRequest;
import com.siyang.animalshelter.dto.ShelterResponse;
import com.siyang.animalshelter.exception.AnimalNotFoundException;
import com.siyang.animalshelter.exception.ShelterNotFoundException;
import com.siyang.animalshelter.repository.AnimalRepository;
import com.siyang.animalshelter.repository.ShelterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ShelterService {

    private final ShelterRepository shelterRepository;
    private final AnimalRepository animalRepository;

    public ShelterService(ShelterRepository shelterRepository, AnimalRepository animalRepository) {
        this.shelterRepository = shelterRepository;
        this.animalRepository = animalRepository;
    }

    public ShelterResponse create(CreateShelterRequest request) {
        return ShelterResponse.from(shelterRepository.save(new Shelter(request.name(), request.capacity())));
    }

    public List<ShelterResponse> findAll() {
        return shelterRepository.findAll().stream().map(ShelterResponse::from).toList();
    }

    /**
     * TODO(you) 2c: 把一只已有的 animal 放进一个已有的 shelter。  约 6 行
     *   1. 查 shelter，没有 -> ShelterNotFoundException
     *   2. 查 animal，没有 -> AnimalNotFoundException
     *   3. 用你在 2b 写的方法连接两者
     *   4. 返回这只 animal 的 DTO
     *   方法上加 @Transactional（org.springframework.transaction.annotation）。
     *   想一想：你可能不需要调用 save()。为什么？（提示词：dirty checking）
     */
    @Transactional
    public AnimalResponse addAnimal(Long shelterId, Long animalId) {
        Shelter shelter = shelterRepository.findById(shelterId).orElseThrow(() -> new ShelterNotFoundException(shelterId));
        Animal animal = animalRepository.findById(animalId).orElseThrow(() -> new AnimalNotFoundException(animalId));
        shelter.addAnimal(animal);
        return AnimalResponse.from(animal);
    }

    /**
     * Returns all animals in one shelter.
     */
    @Transactional(readOnly = true)
    public List<AnimalResponse> findAnimals(Long shelterId) {
        Shelter shelter = shelterRepository.findById(shelterId).orElseThrow(() -> new ShelterNotFoundException(shelterId));
        List<Animal> animals = shelter.getAnimals();
        List<AnimalResponse> responses = new ArrayList<>();
        for (Animal animal : animals) {
            responses.add(AnimalResponse.from(animal));
        }
        return responses;
    }
}
