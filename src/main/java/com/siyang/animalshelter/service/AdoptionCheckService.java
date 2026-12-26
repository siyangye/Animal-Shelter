package com.siyang.animalshelter.service;

import com.siyang.animalshelter.component.HomeCheck;
import com.siyang.animalshelter.component.VetCheck;
import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.exception.VetCheckFailedException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Stage 8: CompletableFuture. The vet check and the home check do not depend on each other,
 * so they run at the same time on two pool threads.
 *
 * No @Transactional here: a transaction belongs to ONE thread and does not move to the pool threads.
 */
@Service
public class AdoptionCheckService {

    public enum CheckResult { APPROVED, REJECTED, NEEDS_MANUAL_REVIEW }

    private final VetCheck vetCheck;
    private final HomeCheck homeCheck;
    private final Executor executor;

    // "applicationTaskExecutor" is the ThreadPoolTaskExecutor that Spring Boot makes for us.
    public AdoptionCheckService(VetCheck vetCheck,
                                HomeCheck homeCheck,
                                @Qualifier("applicationTaskExecutor") Executor executor) {
        this.vetCheck = vetCheck;
        this.homeCheck = homeCheck;
        this.executor = executor;
    }

    public CheckResult review(Animal animal, String adopterName) {
        CompletableFuture<Boolean> vet =
                CompletableFuture.supplyAsync(() -> vetPasses(animal), executor);
        CompletableFuture<Boolean> home =
                CompletableFuture.supplyAsync(() -> homeCheck.passes(adopterName), executor);

        return vet.thenCombine(home, (vetOk, homeOk) ->
                        vetOk && homeOk ? CheckResult.APPROVED : CheckResult.REJECTED)
                .exceptionally(error -> CheckResult.NEEDS_MANUAL_REVIEW)   // a system failure, not a "no"
                .join();   // wait here for the final answer
    }

    /** A Supplier cannot throw a checked exception, so we turn the vet's "no" into false. */
    private boolean vetPasses(Animal animal) {
        try {
            vetCheck.check(animal);
            return true;
        } catch (VetCheckFailedException e) {
            return false;
        }
    }
}
