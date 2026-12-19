package com.siyang.animalshelter.lifecycle;

import com.siyang.animalshelter.component.AnimalNameFormatter;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * A bean that writes a line at each step of its life.
 * It is not a @Component: the test creates it by hand.
 */
public class LifecycleDemoBean {

    private AnimalNameFormatter formatter;

    public LifecycleDemoBean() {
        LifecycleRecorder.record("1 constructor");     // formatter is still null here
    }

    @Autowired
    public void setFormatter(AnimalNameFormatter formatter) {
        this.
                formatter = formatter;
        LifecycleRecorder.record("2 dependency injected");
    }

    // Spring must call this method ONCE, after all dependencies are injected. One annotation.
    @PostConstruct
    public void init() {
        LifecycleRecorder.record("4 @PostConstruct");  // formatter is ready to use here
    }

    // Spring must call this method when the context closes, before the bean is thrown away. One annotation.
    @PreDestroy
    public void cleanup() {
        LifecycleRecorder.record("6 @PreDestroy");
    }
}
