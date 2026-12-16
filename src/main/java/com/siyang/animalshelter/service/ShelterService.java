package com.siyang.animalshelter.service;

import com.siyang.animalshelter.domain.Shelter;
import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.CreateShelterRequest;
import com.siyang.animalshelter.dto.ShelterResponse;
import com.siyang.animalshelter.repository.AnimalRepository;
import com.siyang.animalshelter.repository.ShelterRepository;
import org.springframework.stereotype.Service;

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
    public AnimalResponse addAnimal(Long shelterId, Long animalId) {
        throw new UnsupportedOperationException("TODO 2c");
    }

    /**
     * TODO(you) 2d: 返回这个 shelter 里所有的 animal（DTO 的 list）。  约 4 行
     *   shelter 不存在 -> ShelterNotFoundException
     *   方法上加 @Transactional(readOnly = true)，因为 animals 是 LAZY 加载的。
     */
    public List<AnimalResponse> findAnimals(Long shelterId) {
        throw new UnsupportedOperationException("TODO 2d");
    }
}
