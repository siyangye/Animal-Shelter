package com.siyang.animalshelter.service;

import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.domain.Cat;
import com.siyang.animalshelter.domain.Dog;
import com.siyang.animalshelter.domain.GuardDog;
import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.CreateAnimalRequest;
import com.siyang.animalshelter.dto.UpdateAnimalRequest;
import com.siyang.animalshelter.exception.AnimalNotFoundException;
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

    /**
     * TODO(you) 1a: 创建一只动物，保存到数据库，返回 AnimalResponse。  约 8 行
     *   1. 根据 request.species() new 一个 Cat、Dog 或 GuardDog（提示：switch expression）
     *      其他的值：throw new IllegalArgumentException(...)
     *   2. animalRepository.save(animal) 会返回保存后的 entity（这时才有 id）
     *   3. 用 AnimalResponse.from(...) 转成 DTO
     */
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
            throw new IllegalArgumentException("Unknown species");
        }
        Animal saved = animalRepository.save(animal);
        return AnimalResponse.from(saved);
    }

    /**
     * TODO(you) 1b: 按 id 查一只动物。没有的话 throw new AnimalNotFoundException(id)。  约 3 行
     *   提示：findById() 返回 Optional<Animal>，你已经学过 orElseThrow。
     */
    public AnimalResponse findById(Long id) {
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new AnimalNotFoundException(id)); // orElseThrow takes a Supplier and returns the Animal (or throws if empty)
        return AnimalResponse.from(animal);
    }

    /**
     * TODO(you) 1c: 修改 name 和 age。  约 4 行
     *   查出来（没有 -> AnimalNotFoundException）-> animal.update(...) -> save -> 转成 DTO
     */
    public AnimalResponse update(Long id, UpdateAnimalRequest request) {
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new AnimalNotFoundException(id));
        animal.update(request.name(), request.age());
        animalRepository.save(animal);//save in db
        return AnimalResponse.from(animal);
    }

    /**
     * TODO(you) 1d: 删除一只动物。id 不存在的话 throw new AnimalNotFoundException(id)。  约 4 行
     *   提示：existsById()、deleteById()
     */
    public void delete(Long id) {
        boolean check = animalRepository.existsById(id);
        if (check){
            animalRepository.deleteById(id);
        }else {
            throw new AnimalNotFoundException(id);}

    }
}
