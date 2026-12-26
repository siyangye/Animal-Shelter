package com.siyang.animalshelter.service;

import com.siyang.animalshelter.component.HomeCheck;
import com.siyang.animalshelter.component.VetCheck;
import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.exception.VetCheckFailedException;
import com.siyang.animalshelter.service.AdoptionCheckService.CheckResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
class AdoptionCheckServiceTest {

    @Autowired
    private AdoptionCheckService service;

    @MockitoBean
    private VetCheck vetCheck;

    @MockitoBean
    private HomeCheck homeCheck;

    private final Animal animal = mock(Animal.class);

    @Test
    void bothPassMeansApproved() {
        when(homeCheck.passes("Amy")).thenReturn(true);

        assertEquals(CheckResult.APPROVED, service.review(animal, "Amy"));
    }

    @Test
    void vetSaysNoMeansRejected() throws VetCheckFailedException {
        when(homeCheck.passes("Amy")).thenReturn(true);
        doThrow(new VetCheckFailedException("sick")).when(vetCheck).check(any());

        assertEquals(CheckResult.REJECTED, service.review(animal, "Amy"));
    }

    @Test
    void homeSaysNoMeansRejected() {
        when(homeCheck.passes("Amy")).thenReturn(false);

        assertEquals(CheckResult.REJECTED, service.review(animal, "Amy"));
    }

    @Test
    void systemFailureNeedsManualReview() {
        when(homeCheck.passes("Amy")).thenThrow(new IllegalStateException("system down"));

        assertEquals(CheckResult.NEEDS_MANUAL_REVIEW, service.review(animal, "Amy"));
    }

    /** Each check waits for the other one to start. This only works if they run at the same time. */
    @Test
    void checksRunInParallel() throws VetCheckFailedException {
        CountDownLatch bothStarted = new CountDownLatch(2);
        doAnswer(call -> {
            bothStarted.countDown();
            if (!bothStarted.await(2, TimeUnit.SECONDS)) {
                throw new IllegalStateException("home check never started");
            }
            return null;
        }).when(vetCheck).check(any());
        when(homeCheck.passes("Amy")).thenAnswer(call -> {
            bothStarted.countDown();
            return bothStarted.await(2, TimeUnit.SECONDS);
        });

        assertEquals(CheckResult.APPROVED, service.review(animal, "Amy"));
    }
}
