package com.siyang.animalshelter.controller;

import com.siyang.animalshelter.messaging.AdoptionEvent;
import com.siyang.animalshelter.messaging.AdoptionEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** A small door to publish an event by hand, for Kafka practice. */
@RestController
@RequestMapping("/api/adoption-events")
public class AdoptionEventController {

    private final AdoptionEventPublisher publisher;

    public AdoptionEventController(AdoptionEventPublisher publisher) {
        this.publisher = publisher;
    }

    @PostMapping("/{animalId}")
    @ResponseStatus(HttpStatus.ACCEPTED)   // 202: we accepted it, the work happens later
    public void publish(@PathVariable Long animalId,
                        @RequestParam(defaultValue = "APPROVED") String type) {
        publisher.publish(new AdoptionEvent(animalId, type));
    }
}
