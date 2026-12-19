package com.siyang.animalshelter.config;

/** Says which environment the app runs in. There is one implementation per profile. */
public interface EnvironmentLabel {

    String label();
}
