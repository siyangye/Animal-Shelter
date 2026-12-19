package com.siyang.animalshelter.settings;

import com.siyang.animalshelter.config.AppConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

/** Stage 3, step 8b: @Value vs @ConfigurationProperties. */
class ConfigurationTest {

    /** Reads application.properties, like the real app. No database is started. */
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withInitializer(new ConfigDataApplicationContextInitializer());

    // ---- @Value ----

    @Test
    void valueReadsSettingsFromTheFile() {
        runner.withBean(CapacityPolicyByValue.class).run(ctx -> {
            var policy = ctx.getBean(CapacityPolicyByValue.class);
            assertThat(policy.capacityFor(null)).isEqualTo(100);
            assertThat(policy.capacityFor(30)).isEqualTo(30);
            assertThat(policy.waitlistLimit()).isEqualTo(20);
        });
    }

    @Test
    void valueUsesTheDefaultWhenTheKeyIsMissing() {
        runner.withBean(CapacityPolicyByValue.class).run(ctx ->
                assertThat(ctx.getBean(CapacityPolicyByValue.class).maxVisitors()).isEqualTo(5));
    }

    @Test
    void valueCanBeOverriddenFromOutside() {
        runner.withPropertyValues("shelter.default-capacity=50", "shelter.max-visitors=8")
                .withBean(CapacityPolicyByValue.class).run(ctx -> {
                    assertThat(ctx.getBean(CapacityPolicyByValue.class).capacityFor(null)).isEqualTo(50);
                    assertThat(ctx.getBean(CapacityPolicyByValue.class).maxVisitors()).isEqualTo(8);
                });
    }

    // ---- @ConfigurationProperties ----

    @Test
    void propertiesAreBoundIntoOneTypedObject() {
        runner.withUserConfiguration(AppConfig.class).run(ctx -> {
            assertThat(ctx).hasNotFailed();
            var p = ctx.getBean(ShelterProperties.class);
            assertThat(p.defaultCapacity()).isEqualTo(100);
            assertThat(p.waitlistLimit()).isEqualTo(20);
            assertThat(p.contactEmail()).isEqualTo("help@shelter.example");
        });
    }

    @Test
    void nestedSettingsAndTypeConversionWork() {
        runner.withUserConfiguration(AppConfig.class).run(ctx -> {
            var hours = ctx.getBean(ShelterProperties.class).openingHours();
            assertThat(hours.open()).isEqualTo(LocalTime.of(9, 0));     // the text "09:00" became a LocalTime
            assertThat(hours.close()).isEqualTo(LocalTime.of(17, 0));
        });
    }

    @Test
    void bindingIsRelaxedSoCamelCaseAlsoWorks() {
        runner.withUserConfiguration(AppConfig.class).withPropertyValues("shelter.waitlistLimit=99").run(ctx ->
                assertThat(ctx.getBean(ShelterProperties.class).waitlistLimit()).isEqualTo(99));
    }

    @Test
    void invalidValueStopsTheStartup() {
        runner.withUserConfiguration(AppConfig.class).withPropertyValues("shelter.default-capacity=0").run(ctx -> {
            assertThat(ctx).hasFailed();
            assertThat(ctx.getStartupFailure()).hasStackTraceContaining("defaultCapacity");
        });
    }

    @Test
    void typedObjectCanBeInjectedIntoAnyBean() {
        runner.withUserConfiguration(AppConfig.class).withBean(CapacityPolicy.class).run(ctx -> {
            assertThat(ctx.getBean(CapacityPolicy.class).capacityFor(null)).isEqualTo(100);
            assertThat(ctx.getBean(CapacityPolicy.class).capacityFor(7)).isEqualTo(7);
        });
    }
}
