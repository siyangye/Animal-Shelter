package com.siyang.animalshelter.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** TEST ONLY: a controller that fails in an unexpected way, to test the "safety net" handler. */
@RestController
class BoomController {

    @GetMapping("/test/boom")
    String boom() {
        throw new RuntimeException("secret detail: password=hunter2");
    }
}
