package com.siyang.animalshelter.config;

import org.springframework.stereotype.Component;

// TODO(you) 8a-2: create this bean ONLY when the profile "dev" is active. One annotation.
@Component
public class DevEnvironmentLabel implements EnvironmentLabel {

    @Override
    public String label() {
        return "DEV (H2 in-memory)";
    }
}
