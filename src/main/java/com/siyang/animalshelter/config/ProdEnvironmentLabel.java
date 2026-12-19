package com.siyang.animalshelter.config;

import org.springframework.stereotype.Component;

// TODO(you) 8a-3: create this bean ONLY when the profile "prod" is active. One annotation.
@Component
public class ProdEnvironmentLabel implements EnvironmentLabel {

    @Override
    public String label() {
        return "PROD (PostgreSQL)";
    }
}
