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
// TODO(you) 10b-1: turn on Mockito for this class (one annotation here).
class AnimalServiceTest {

    // TODO(you) 10b-2: make this a fake repository.
    AnimalRepository animalRepository;

    // TODO(you) 10b-3: make Mockito build the REAL AnimalService and put the fake repository inside it.
    AnimalService animalService;

    // 10b-4: GET one animal
    @Test
    @DisplayName("findById returns the animal as a DTO")
    void findByIdReturnsDto() {
        // Given: tell the fake repository: findById(1L) -> Optional.of(new Cat("Kitty", 2))   (when(...).thenReturn(...))
        // When:  call animalService.findById(1L)
        // Then:  the response has name "Kitty", age 2, species "Cat", sound "meow"
        fail("TODO 10b-4");
    }

    // 10b-5: GET one animal that does not exist
    @Test
    @DisplayName("findById throws AnimalNotFoundException when the id does not exist")
    void findByIdThrowsWhenMissing() {
        // Given: findById(99L) -> Optional.empty()
        // When/Then: assertThrows(AnimalNotFoundException.class, () -> ...)
        fail("TODO 10b-5");
    }

    // 10b-6: POST a Cat
    @Test
    @DisplayName("create saves a Cat built from the request")
    void createSavesACat() {
        // Given: save(any()) returns the same object it was given.  Use: thenAnswer(inv -> inv.getArgument(0))
        // When:  animalService.create(new CreateAnimalRequest("Cat", "Luna", 1))
        // Then:  (a) the response says species "Cat", name "Luna", age 1
        //        (b) the object that went into save() really is a Cat with name "Luna" and age 1.
        //            Use an ArgumentCaptor<Animal>:  verify(animalRepository).save(captor.capture());
        fail("TODO 10b-6");
    }

    // 10b-7: POST a Dog (a different branch of the if/else)
    @Test
    @DisplayName("create saves a Dog when species is Dog")
    void createSavesADog() {
        // Same plan as the Cat test, but species "Dog". Check that the saved object is a Dog (not a Cat).
        fail("TODO 10b-7");
    }

    // 10b-8: POST an unknown species
    @Test
    @DisplayName("create throws UnknownSpeciesException and saves nothing for an unknown species")
    void createRejectsUnknownSpecies() {
        // When/Then: assertThrows(UnknownSpeciesException.class, ...) with species "Dragon"
        // And also prove that nothing was saved:  verify(animalRepository, never()).save(any());
        fail("TODO 10b-8");
    }

    // 10b-9: PUT
    @Test
    @DisplayName("update changes the name and age and saves")
    void updateChangesNameAndAge() {
        // Given: findById(1L) -> Optional.of(cat named "Old", age 5)
        // When:  animalService.update(1L, new UpdateAnimalRequest("New", 6))
        // Then:  the response has name "New" and age 6, and save() was called with that animal
        fail("TODO 10b-9");
    }

    // 10b-10: DELETE
    @Test
    @DisplayName("delete removes an existing animal")
    void deleteRemovesExisting() {
        // Given: existsById(1L) -> true
        // When:  animalService.delete(1L)
        // Then:  verify(animalRepository).deleteById(1L)
        fail("TODO 10b-10");
    }

    // 10b-11: DELETE something that is not there
    @Test
    @DisplayName("delete throws AnimalNotFoundException and deletes nothing when the id does not exist")
    void deleteThrowsWhenMissing() {
        // Given: existsById(99L) -> false
        // When/Then: assertThrows(AnimalNotFoundException.class, ...)  and  verify(animalRepository, never()).deleteById(any());
        fail("TODO 10b-11");
    }
}
