package com.siyang.animalshelter.config;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

// This bean exists ONLY when the profile "prod" is active.
@Component
@Profile("prod")
public class ProdEnvironmentLabel implements EnvironmentLabel {

    @Override
    public String label() {
        return "PROD (PostgreSQL)";
    }
}
