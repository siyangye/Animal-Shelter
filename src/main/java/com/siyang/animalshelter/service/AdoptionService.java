package com.siyang.animalshelter.service;

import com.siyang.animalshelter.component.VetCheck;
import com.siyang.animalshelter.domain.AdoptionApplication;
import com.siyang.animalshelter.domain.Animal;
import com.siyang.animalshelter.domain.ApplicationStatus;
import com.siyang.animalshelter.exception.VetCheckFailedException;
import com.siyang.animalshelter.repository.AdoptionApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Stage 6, step 11c: @Transactional. Approving one adoption changes several rows.
 * Either ALL of the changes happen, or NONE of them.
 *
 * Do not call save(): inside a transaction, Hibernate writes your changes by itself (dirty checking).
 * Put @Transactional on METHODS in this exercise, not on the class.
 */
@Service
public class AdoptionService {

    private final AdoptionApplicationRepository applicationRepository;
    private final VetCheck vetCheck;

    public AdoptionService(AdoptionApplicationRepository applicationRepository, VetCheck vetCheck) {
        this.applicationRepository = applicationRepository;
        this.vetCheck = vetCheck;
    }

    // TODO(you) 11c-2 and 11c-3: make this method transactional. A failed vet check must also undo everything.
    //   Run the tests after 11c-2 and read which one is still red. Why is that one special?
    public void approve(Long applicationId) throws VetCheckFailedException {
        // TODO(you) 11c-1:
        //   1. load the application (findById). If it does not exist: throw new IllegalArgumentException(...)
        //   2. if its status is not PENDING: throw new IllegalStateException(...)
        //   3. approve the application, and mark its animal as adopted
        //   4. reject every OTHER application that is still PENDING for the same animal
        //   5. LAST: vetCheck.check(animal)
        throw new UnsupportedOperationException("TODO 11c-1");
    }

    // TODO(you) 11c-4: approve several applications: all of them, or none of them.
    //   The loop is ready. Think first: each approve() call already has @Transactional. Why is that not enough here?
    public void approveAll(List<Long> applicationIds) throws VetCheckFailedException {
        for (Long id : applicationIds) {
            approve(id);
        }
    }

    /** Do NOT change this method. It is the self-invocation experiment of 11c-5 (see the test). */
    public void approveFromSameClass(Long applicationId) throws VetCheckFailedException {
        approve(applicationId);   // this.approve(...)
    }
}
