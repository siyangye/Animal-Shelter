package com.siyang.animalshelter.service;

import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.domain.Cat;
import com.siyang.animalshelter.domain.Dog;
import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.CreateAnimalRequest;
import com.siyang.animalshelter.dto.UpdateAnimalRequest;
import com.siyang.animalshelter.exception.AnimalNotFoundException;
import com.siyang.animalshelter.exception.UnknownSpeciesException;
import com.siyang.animalshelter.repository.AnimalRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Stage 5, step 10b: a UNIT test of AnimalService. No Spring, no database, no HTTP. It runs in milliseconds.
 * Run: ./mvnw test -Dtest=AnimalServiceTest
 *
 * The idea: AnimalService needs an AnimalRepository. We do not want a real database,
 * so we give the service a FAKE repository (a mock) that we control.
 * All the imports you need are already here.
 *
 * YOU write the tests. Each test below has a plan in the comment. Replace the fail(...) line with real code.
 * Later I will break AnimalService on purpose (a "mutant"). Your tests must go red for every break.
 */
@ExtendWith(MockitoExtension.class)
class AnimalServiceTest {

    /** A fake repository. Mockito creates it. We decide what it returns. */
    @Mock
    AnimalRepository animalRepository;

    /** The REAL service. Mockito builds it and passes the fake repository to its constructor. */
    @InjectMocks
    AnimalService animalService;

    // 10b-4: GET one animal
    @Test
    @DisplayName("findById returns the animal as a DTO")
    void findByIdReturnsDto() {
        // Given: the fake repository returns a Cat when asked for id 1
        when(animalRepository.findById(1L)).thenReturn(Optional.of(new Cat("Kitty", 2)));

        // When
        AnimalResponse response = animalService.findById(1L);

        // Then: the entity was turned into a DTO with the right values
        assertThat(response.name()).isEqualTo("Kitty");
        assertThat(response.age()).isEqualTo(2);
        assertThat(response.species()).isEqualTo("Cat");
        assertThat(response.sound()).isEqualTo("meow");
    }

    // 10b-5: GET one animal that does not exist
    @Test
    @DisplayName("findById throws AnimalNotFoundException when the id does not exist")
    void findByIdThrowsWhenMissing() {
        // Given: the fake repository finds nothing for id 99
        when(animalRepository.findById(99L)).thenReturn(Optional.empty());

        // When/Then: the service throws the "not found" exception
        assertThrows(AnimalNotFoundException.class, () -> animalService.findById(99L));
    }

    // 10b-6: POST a Cat
    @Test
    @DisplayName("create saves a Cat built from the request")
    void createSavesACat() {
        // Given: the fake save() returns the same object it was given
        when(animalRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // When
        AnimalResponse response = animalService.create(new CreateAnimalRequest("Cat", "Luna", 1));

        // Then (a): the response is correct
        assertThat(response.species()).isEqualTo("Cat");
        assertThat(response.name()).isEqualTo("Luna");
        assertThat(response.age()).isEqualTo(1);

        // Then (b): the object that went into save() is really a Cat with the right values
        ArgumentCaptor<Animal> captor = ArgumentCaptor.forClass(Animal.class);
        verify(animalRepository).save(captor.capture());
        Animal savedAnimal = captor.getValue();
        assertThat(savedAnimal).isInstanceOf(Cat.class);
        assertThat(savedAnimal.getName()).isEqualTo("Luna");
        assertThat(savedAnimal.getAge()).isEqualTo(1);
    }

    // 10b-7: POST a Dog (a different branch of the if/else)
    @Test
    @DisplayName("create saves a Dog when species is Dog")
    void createSavesADog() {
        // Same plan as the Cat test, but species "Dog". Check that the saved object is a Dog (not a Cat).
        when(animalRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // When
        AnimalResponse response = animalService.create(new CreateAnimalRequest("Dog", "Scratchy", 1));

        // Then (a): the response is correct
        assertThat(response.species()).isEqualTo("Dog");
    }

    // 10b-8: POST an unknown species
    @Test
    @DisplayName("create throws UnknownSpeciesException and saves nothing for an unknown species")
    void createRejectsUnknownSpecies() {
        // When/Then: an unknown species is rejected
        assertThrows(UnknownSpeciesException.class,
                () -> animalService.create(new CreateAnimalRequest("Dragon", "Smaug", 100)));

        // And nothing was saved
        verify(animalRepository, never()).save(any());
    }

    // 10b-9: PUT
    @Test
    @DisplayName("update changes the name and age and saves")
    void updateChangesNameAndAge() {
        // Given: an existing cat named "Old", age 5
        Cat cat = new Cat("Old", 5);
        when(animalRepository.findById(1L)).thenReturn(Optional.of(cat));

        // When
        AnimalResponse response = animalService.update(1L, new UpdateAnimalRequest("New", 6));

        // Then: the response has the new values
        assertThat(response.name()).isEqualTo("New");
        assertThat(response.age()).isEqualTo(6);

        // And the SAME animal (with the new values) was saved
        verify(animalRepository).save(cat);
        assertThat(cat.getName()).isEqualTo("New");
        assertThat(cat.getAge()).isEqualTo(6);
    }

    // 10b-10: DELETE
    @Test
    @DisplayName("delete removes an existing animal")
    void deleteRemovesExisting() {
        // Given: the animal exists
        when(animalRepository.existsById(1L)).thenReturn(true);

        // When
        animalService.delete(1L);

        // Then: the repository was told to delete id 1 - verify 检查一个方法是否被调用过
        verify(animalRepository).deleteById(1L);
    }

    // 10b-11: DELETE something that is not there
    @Test
    @DisplayName("delete throws AnimalNotFoundException and deletes nothing when the id does not exist")
    void deleteThrowsWhenMissing() {
        // Given: the animal does not exist
        when(animalRepository.existsById(99L)).thenReturn(false);

        // When/Then: the service throws, and deletes nothing
        assertThrows(AnimalNotFoundException.class, () -> animalService.delete(99L));
        verify(animalRepository, never()).deleteById(any());
    }
}
