package com.siyang.animalshelter.service;

import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.domain.Shelter;
import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.CreateShelterRequest;
import com.siyang.animalshelter.dto.ShelterResponse;
import com.siyang.animalshelter.exception.AnimalNotFoundException;
import com.siyang.animalshelter.exception.ShelterFullException;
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
     * Puts an existing animal into an existing shelter and returns the animal.
     * Throws ShelterNotFoundException or AnimalNotFoundException (404) if an id does not exist.
     * No save() is needed: inside a transaction, Hibernate saves the change by dirty checking.
     */
    @Transactional
    public AnimalResponse addAnimal(Long shelterId, Long animalId) {
        Shelter shelter = shelterRepository.findById(shelterId).orElseThrow(() -> new ShelterNotFoundException(shelterId));
        Animal animal = animalRepository.findById(animalId).orElseThrow(() -> new AnimalNotFoundException(animalId));
        // Business rule: a full shelter cannot take one more animal. Check BEFORE adding.
        if (shelter.getAnimals().size() >= shelter.getCapacity()) {
            throw new ShelterFullException(shelterId, shelter.getCapacity());
        }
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
