package com.siyang.animalshelter.lifecycle;

import com.siyang.animalshelter.component.AnimalNameFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Stage 2, step 7d: the life of a bean, step by step. */
class BeanLifecycleTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withBean(AnimalNameFormatter.class)
            .withBean(LoggingBeanPostProcessor.class)
            .withBean(LifecycleDemoBean.class);

    @BeforeEach
    void clearEvents() {
        LifecycleRecorder.clear();
    }

    @Test
    void stepsHappenInTheRightOrderWhileTheContextIsRunning() {
        runner.run(ctx -> {
            assertThat(ctx).hasNotFailed();
            assertThat(LifecycleRecorder.events()).containsExactly(
                    "1 constructor",
                    "2 dependency injected",
                    "3 BeanPostProcessor before init",
                    "4 @PostConstruct",
                    "5 BeanPostProcessor after init");
        });
    }

    @Test
    void preDestroyRunsWhenTheContextCloses() {
        runner.run(ctx -> assertThat(LifecycleRecorder.events()).doesNotContain("6 @PreDestroy"));
        // run() has closed the context here
        assertThat(LifecycleRecorder.events()).endsWith("6 @PreDestroy");
        assertThat(LifecycleRecorder.events()).hasSize(6);
    }

    @Test
    void postProcessorOnlyReactsToTheDemoBean() {
        runner.run(ctx -> {
            List<String> before = LifecycleRecorder.events().stream().filter(e -> e.startsWith("3 ")).toList();
            assertThat(before).hasSize(1);   // AnimalNameFormatter also passes the post processor, but must not be recorded
            assertThat(ctx.getBean(AnimalNameFormatter.class)).isNotNull();   // and it must not be removed
        });
    }
}
