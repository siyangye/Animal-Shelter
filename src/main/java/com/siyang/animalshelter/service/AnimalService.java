package com.siyang.animalshelter.service;

import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.domain.Cat;
import com.siyang.animalshelter.domain.Dog;
import com.siyang.animalshelter.domain.GuardDog;
import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.CreateAnimalRequest;
import com.siyang.animalshelter.dto.UpdateAnimalRequest;
import com.siyang.animalshelter.exception.AnimalNotFoundException;
import com.siyang.animalshelter.exception.UnknownSpeciesException;
import com.siyang.animalshelter.repository.AnimalRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Business logic. It knows nothing about HTTP. */
@Service
public class AnimalService {

    private final AnimalRepository animalRepository;

    // constructor injection: Spring sees this constructor and passes the repository in
    public AnimalService(AnimalRepository animalRepository) {
        this.animalRepository = animalRepository;
    }

    /** EXAMPLE (done for you): entities from the database -> DTOs for the client. */
    public List<AnimalResponse> findAll() {
        return animalRepository.findAll()
                .stream()
                .map(AnimalResponse::from)
                .toList();
    }

    /** Creates a Cat, Dog or GuardDog from request.species(), saves it, and returns it as a DTO. */
    public AnimalResponse create( CreateAnimalRequest request) {
        String species = request.species();
        Animal animal;
        if (species.equals("Cat")){
            animal = new Cat(request.name(), request.age());
        }
        else if (species.equals("Dog")){
            animal = new Dog(request.name(), request.age());
        }
        else if (species.equals("GuardDog")){
            animal = new GuardDog(request.name(), request.age());
        }
        else{
            // throw UnknownSpeciesException(species) instead (a clear exception the handler can answer with 400).
            throw new UnknownSpeciesException(species);
        }
        Animal saved = animalRepository.save(animal);
        return AnimalResponse.from(saved);
    }

    /** Finds one animal by id. Throws AnimalNotFoundException (404) if there is none. */
    public AnimalResponse findById(Long id) {
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new AnimalNotFoundException(id)); // orElseThrow takes a Supplier and returns the Animal (or throws if empty)
        return AnimalResponse.from(animal);
    }

    /** Changes the name and age of an animal. Throws AnimalNotFoundException (404) if there is none. */
    public AnimalResponse update(Long id, UpdateAnimalRequest request) {
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new AnimalNotFoundException(id));
        animal.update(request.name(), request.age());
        animalRepository.save(animal);//save in db
        return AnimalResponse.from(animal);
    }

    /** Deletes an animal by id. Throws AnimalNotFoundException (404) if there is none. */
    public void delete(Long id) {
        boolean check = animalRepository.existsById(id);
        if (check){
            animalRepository.deleteById(id);
        }else {
            throw new AnimalNotFoundException(id);}

    }
}
