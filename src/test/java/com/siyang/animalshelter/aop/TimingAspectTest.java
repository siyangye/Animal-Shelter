package com.siyang.animalshelter.aop;

import com.siyang.animalshelter.domain.Cat;
import com.siyang.animalshelter.dto.AnimalResponse;
import com.siyang.animalshelter.dto.CreateAnimalRequest;
import com.siyang.animalshelter.exception.AnimalNotFoundException;
import com.siyang.animalshelter.repository.AnimalRepository;
import com.siyang.animalshelter.service.AnimalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Stage 6, step 11b: Spring AOP. Run: ./mvnw test -Dtest=TimingAspectTest */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TimingAspectTest {

    @Autowired AnimalService animalService;
    @Autowired AnimalRepository animalRepository;
    @Autowired MethodTimingRecorder recorder;
    @Autowired MockMvc mockMvc;

    @BeforeEach
    void emptyTheNotebook() {
        recorder.clear();
    }

    @Test
    @DisplayName("11b-3 a service call is timed once, with the class and method name")
    void aServiceCallIsTimed() {
        animalService.findAll();

        assertThat(recorder.timings()).hasSize(1);
        assertThat(recorder.timings().get(0).method()).isEqualTo("AnimalService.findAll");
        assertThat(recorder.timings().get(0).nanos()).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("11b-3 the aspect does not change the return value: the real method really ran")
    void theReturnValueIsUnchanged() {
        AnimalResponse created = animalService.create(new CreateAnimalRequest("Cat", "Luna", 1));

        assertThat(created.name()).isEqualTo("Luna");
        assertThat(created.id()).isNotNull();                       // it was saved: the real create() ran
        assertThat(animalRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("11b-3 an exception reaches the caller unchanged, and the call is still timed")
    void anExceptionPassesThrough() {
        assertThrows(AnimalNotFoundException.class, () -> animalService.findById(99999L));

        assertThat(recorder.timings()).extracting(MethodTimingRecorder.Timing::method).containsExactly("AnimalService.findById");
    }

    @Test
    @DisplayName("11b-4 a failed call is recorded with the exception name")
    void aFailureIsRecorded() {
        assertThrows(AnimalNotFoundException.class, () -> animalService.findById(99999L));

        assertThat(recorder.failures()).containsExactly("AnimalService.findById -> AnimalNotFoundException");
    }

    @Test
    @DisplayName("11b-4 a call that works is NOT recorded as a failure")
    void aGoodCallIsNotAFailure() {
        animalService.findAll();

        assertThat(recorder.failures()).isEmpty();
    }

    @Test
    @DisplayName("11b-5 the arguments are recorded before the call")
    void theArgumentsAreRecorded() {
        Long id = animalRepository.save(new Cat("Kitty", 2)).getId();

        animalService.findById(id);

        assertThat(recorder.calls()).containsExactly("AnimalService.findById[" + id + "]");
    }

    @Test
    @DisplayName("11b-2 only the service package is measured, not the repository")
    void theRepositoryIsNotMeasured() {
        animalRepository.count();
        animalRepository.findAll();

        assertThat(recorder.timings()).isEmpty();
    }

    @Test
    @DisplayName("11b-2 a request through the controller measures the service, not the controller")
    void theControllerIsNotMeasured() throws Exception {
        mockMvc.perform(get("/api/animals")).andExpect(status().isOk());

        assertThat(recorder.timings()).extracting(MethodTimingRecorder.Timing::method).containsExactly("AnimalService.findAll");
    }

    @Test
    @DisplayName("11b-1 the service bean is now a proxy (the same idea as 11a)")
    void theServiceBeanIsAProxy() {
        assertThat(AopUtils.isAopProxy(animalService)).isTrue();
        assertThat(AopUtils.isCglibProxy(animalService)).isTrue();          // AnimalService has no interface: CGLIB makes a subclass
        assertThat(animalService.getClass()).isNotEqualTo(AnimalService.class);
        assertThat(AnimalService.class).isAssignableFrom(animalService.getClass());
    }
}
