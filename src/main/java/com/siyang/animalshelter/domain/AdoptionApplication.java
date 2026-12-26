package com.siyang.animalshelter.domain;

import jakarta.persistence.*;

/** One person asks to adopt one animal. Many applications can point to the same animal. */
@Entity
@Table(name = "adoption_applications")
public class AdoptionApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "animal_id")
    private Animal animal;

    private String adopterName;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;

    protected AdoptionApplication() {
    }

    public AdoptionApplication(Animal animal, String adopterName) {
        this.animal = animal;
        this.adopterName = adopterName;
        this.status = ApplicationStatus.PENDING;
    }

    public void approve() {
        this.status = ApplicationStatus.APPROVED;
    }

    public void reject() {
        this.status = ApplicationStatus.REJECTED;
    }

    public Long getId() {
        return id;
    }

    public Animal getAnimal() {
        return animal;
    }

    public String getAdopterName() {
        return adopterName;
    }

    public ApplicationStatus getStatus() {
        return status;
    }
}
