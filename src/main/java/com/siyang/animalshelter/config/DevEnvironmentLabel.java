package com.siyang.animalshelter.config;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

// This bean exists ONLY when the profile "dev" is active.
@Component
@Profile("dev")
public class DevEnvironmentLabel implements EnvironmentLabel {

    @Override
    public String label() {
        return "DEV (H2 in-memory)";
    }
}
