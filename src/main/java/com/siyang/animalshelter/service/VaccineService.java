package com.siyang.animalshelter.service;

import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.domain.Vaccine;
import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.AnimalVaccineReport;
import com.siyang.animalshelter.dto.CreateVaccineRequest;
import com.siyang.animalshelter.dto.VaccineResponse;
import com.siyang.animalshelter.exception.AnimalNotFoundException;
import com.siyang.animalshelter.exception.VaccineNotFoundException;
import com.siyang.animalshelter.repository.AnimalRepository;
import com.siyang.animalshelter.repository.VaccineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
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
     * Gives one vaccine to one animal and returns the animal.
     * Throws AnimalNotFoundException or VaccineNotFoundException (404) if an id does not exist.
     * No save() is needed: inside a transaction, Hibernate saves the change by dirty checking.
     */
    @Transactional
    public AnimalResponse giveVaccine(Long animalId, Long vaccineId) {
        Vaccine vaccine = vaccineRepository.findById(vaccineId).orElseThrow(() -> new VaccineNotFoundException(vaccineId));
        Animal animal = animalRepository.findById(animalId).orElseThrow(() -> new AnimalNotFoundException(animalId));
        animal.addVaccine(vaccine);
        return AnimalResponse.from(animal);
    }

    /**
     * Lists every animal with the names of its vaccines.
     *
     * 4a: 先跑一次，看 console 里的 SQL：1 条查 animals，然后【每只 animal 一条】查 vaccines。这就是 N+1。
     * 4b: 在 AnimalRepository 里写 findAllWithVaccines()（JOIN FETCH），再把下面的 findAll() 换成它。
     */
    @Transactional(readOnly = true)
    public List<AnimalVaccineReport> report() {
        List<AnimalVaccineReport> result = new ArrayList<>();
        for (Animal animal : animalRepository.findAllWithVaccines()) {
            List<String> names = new ArrayList<>();
            for (Vaccine vaccine : animal.getVaccines()) {   // LAZY: this line sends 1 SQL for EACH animal
                names.add(vaccine.getName());
            }
            result.add(new AnimalVaccineReport(animal.getName(), names));
        }
        return result;
    }

    /**
     * Counts the vaccines of one animal.
     *
     * 5a: 这个方法现在【没有】@Transactional。运行 LazyInitHelloTest，读一读 exception 的信息。
     * 5b: 修复它（只需要加一行注解）。
     */
    @Transactional(readOnly = true)
    public int countVaccines(Long animalId) {
        Animal animal = animalRepository.findById(animalId).orElseThrow(() -> new AnimalNotFoundException(animalId));
        return animal.getVaccines().size();   // vaccines is LAZY: it is loaded only now, here
    }

    /**
     * Returns all vaccines that one animal has received.
     * Throws AnimalNotFoundException (404) if the animal does not exist.
     */
    @Transactional(readOnly = true)// the many to many relationship is lazy loading.
    public List<VaccineResponse> findVaccines(Long animalId) {
        Animal animal = animalRepository.findById(animalId).orElseThrow(() -> new AnimalNotFoundException(animalId));
        List<VaccineResponse> responses = new ArrayList<>();
        for (Vaccine v: animal.getVaccines()){
            responses.add(VaccineResponse.from(v));
        }
        return responses;
    }
}
