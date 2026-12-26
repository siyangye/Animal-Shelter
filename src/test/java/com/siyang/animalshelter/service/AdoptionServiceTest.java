package com.siyang.animalshelter.service;

import com.siyang.animalshelter.component.VetCheck;
import com.siyang.animalshelter.domain.AdoptionApplication;
import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.domain.ApplicationStatus;
import com.siyang.animalshelter.domain.Cat;
import com.siyang.animalshelter.domain.Dog;
import com.siyang.animalshelter.exception.VetCheckFailedException;
import com.siyang.animalshelter.repository.AdoptionApplicationRepository;
import com.siyang.animalshelter.repository.AnimalRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;

/**
 * Stage 6, step 11c. Run: ./mvnw test -Dtest=AdoptionServiceTest
 *
 * NOTE: this test class has NO @Transactional. A test transaction would wrap the service transaction
 * and hide the bugs. Here every commit and rollback is real, so we clean the tables ourselves.
 * The judge needs no changes, except the prediction line in 11c-5.
 */
@Disabled("11c exercise not done yet. Remove this line when you start the TODOs in AdoptionService.")
@SpringBootTest
class AdoptionServiceTest {

    @Autowired AdoptionService adoptionService;
    @Autowired AdoptionApplicationRepository applicationRepository;
    @Autowired AnimalRepository animalRepository;
    @MockitoBean VetCheck vetCheck;          // does nothing, unless a test tells it to fail

    Long kittyId;
    Long rexId;
    Long annForKitty;
    Long bobForKitty;
    Long cyForRex;

    @BeforeEach
    void createData() {
        cleanTables();
        Animal kitty = animalRepository.save(new Cat("Kitty", 2));
        Animal rex = animalRepository.save(new Dog("Rex", 3));
        kittyId = kitty.getId();
        rexId = rex.getId();
        annForKitty = applicationRepository.save(new AdoptionApplication(kitty, "Ann")).getId();
        bobForKitty = applicationRepository.save(new AdoptionApplication(kitty, "Bob")).getId();
        cyForRex = applicationRepository.save(new AdoptionApplication(rex, "Cy")).getId();
    }

    @AfterEach
    void cleanTables() {
        applicationRepository.deleteAll();   // first: it has a foreign key to animals
        animalRepository.deleteAll();
    }

    private ApplicationStatus statusOf(Long applicationId) {
        return applicationRepository.findById(applicationId).orElseThrow().getStatus();   // reads the DATABASE again
    }

    private boolean isAdopted(Long animalId) {
        return animalRepository.findById(animalId).orElseThrow().isAdopted();
    }

    @Test
    @DisplayName("11c-1 approve changes the application and the animal")
    void approveSavesBothChanges() throws VetCheckFailedException {
        adoptionService.approve(annForKitty);

        assertThat(statusOf(annForKitty)).isEqualTo(ApplicationStatus.APPROVED);
        assertThat(isAdopted(kittyId)).isTrue();
    }

    @Test
    @DisplayName("11c-1 the other applications for the SAME animal are rejected, others are untouched")
    void approveRejectsTheCompetitors() throws VetCheckFailedException {
        adoptionService.approve(annForKitty);

        assertThat(statusOf(bobForKitty)).isEqualTo(ApplicationStatus.REJECTED);
        assertThat(statusOf(cyForRex)).isEqualTo(ApplicationStatus.PENDING);
    }

    @Test
    @DisplayName("11c-1 an application that is not PENDING cannot be approved")
    void cannotApproveARejectedApplication() throws VetCheckFailedException {
        adoptionService.approve(annForKitty);

        assertThrows(IllegalStateException.class, () -> adoptionService.approve(bobForKitty));

        assertThat(statusOf(bobForKitty)).isEqualTo(ApplicationStatus.REJECTED);
    }

    @Test
    @DisplayName("11c-2 an unchecked exception at the end undoes ALL changes")
    void runtimeExceptionRollsBack() throws VetCheckFailedException {
        doThrow(new IllegalStateException("vet system is down")).when(vetCheck).check(any());

        assertThrows(IllegalStateException.class, () -> adoptionService.approve(annForKitty));

        assertNothingChanged();
    }

    @Test
    @DisplayName("11c-3 a CHECKED exception also undoes all changes")
    void checkedExceptionRollsBack() throws VetCheckFailedException {
        doThrow(new VetCheckFailedException("Kitty is sick")).when(vetCheck).check(any());

        assertThrows(VetCheckFailedException.class, () -> adoptionService.approve(annForKitty));

        assertNothingChanged();
    }

    @Test
    @DisplayName("11c-4 approveAll is all-or-nothing: the second one fails, so the first one is undone too")
    void approveAllIsAllOrNothing() throws VetCheckFailedException {
        // the first vet check passes, the second one fails
        doNothing().doThrow(new VetCheckFailedException("Rex is sick")).when(vetCheck).check(any());

        assertThrows(VetCheckFailedException.class,
                () -> adoptionService.approveAll(List.of(annForKitty, cyForRex)));

        assertNothingChanged();
    }

    @Test
    @DisplayName("11c-5 self-invocation: predict what is in the database")
    void selfInvocationExperiment() {
        try {
            adoptionService.approveFromSameClass(annForKitty);
        } catch (Exception e) {
            System.out.println("11c-5 exception: " + e.getClass().getName() + ": " + e.getMessage());
        }

        // TODO(you) 11c-5: PREDICT before you run. approveFromSameClass() calls this.approve().
        //   What is the status of Ann's application in the database now? PENDING or APPROVED?
        //   Then look in the console for "11c-5 exception:" and explain it.
        ApplicationStatus expected = null;

        assertThat(statusOf(annForKitty)).isEqualTo(expected);
    }

    private void assertNothingChanged() {
        assertThat(statusOf(annForKitty)).isEqualTo(ApplicationStatus.PENDING);
        assertThat(statusOf(bobForKitty)).isEqualTo(ApplicationStatus.PENDING);
        assertThat(statusOf(cyForRex)).isEqualTo(ApplicationStatus.PENDING);
        assertThat(isAdopted(kittyId)).isFalse();
        assertThat(isAdopted(rexId)).isFalse();
    }
}
