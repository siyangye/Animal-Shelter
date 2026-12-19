package com.siyang.animalshelter.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Stage 3, step 8a: profiles.
 * ApplicationContextRunner + ConfigDataApplicationContextInitializer reads the application*.properties files
 * WITHOUT starting a database, so the "prod" test does not need PostgreSQL.
 */
class ProfileTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withInitializer(new ConfigDataApplicationContextInitializer());

    // ---- properties files ----

    @Test
    void withoutProfileTheAppUsesH2() {
        runner.run(ctx -> {
            assertThat(ctx.getEnvironment().getProperty("spring.datasource.url")).isEqualTo("jdbc:h2:mem:shelter");
            assertThat(ctx.getEnvironment().getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("create-drop");
        });
    }

    @Test
    void prodProfileUsesPostgresAndSaferSettings() {
        runner.withPropertyValues("spring.profiles.active=prod").run(ctx -> {
            var env = ctx.getEnvironment();
            assertThat(env.getProperty("spring.datasource.url")).isEqualTo("jdbc:postgresql://localhost:5432/shelter");
            assertThat(env.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");
            assertThat(env.getProperty("spring.jpa.show-sql")).isEqualTo("false");
            assertThat(env.getProperty("spring.h2.console.enabled")).isEqualTo("false");
        });
    }

    @Test
    void prodProfileKeepsSettingsItDoesNotOverride() {
        runner.withPropertyValues("spring.profiles.active=prod").run(ctx ->
                assertThat(ctx.getEnvironment().getProperty("spring.application.name")).isEqualTo("animal-shelter"));
    }

    @Test
    void prodUsernameHasADefaultButCanBeSetByEnvironmentVariable() {
        runner.withPropertyValues("spring.profiles.active=prod").run(ctx ->
                assertThat(ctx.getEnvironment().getProperty("spring.datasource.username")).isEqualTo("shelter"));
        runner.withPropertyValues("spring.profiles.active=prod", "DB_USER=alice").run(ctx ->
                assertThat(ctx.getEnvironment().getProperty("spring.datasource.username")).isEqualTo("alice"));
    }

    @Test
    void prodPasswordComesFromTheEnvironmentAndHasNoDefault() {
        runner.withPropertyValues("spring.profiles.active=prod", "DB_PASSWORD=secret").run(ctx ->
                assertThat(ctx.getEnvironment().getProperty("spring.datasource.password")).isEqualTo("secret"));
        // No default value: if DB_PASSWORD is missing, Spring fails instead of using an empty password (fail fast).
        runner.withPropertyValues("spring.profiles.active=prod").run(ctx ->
                assertThatThrownBy(() -> ctx.getEnvironment().getProperty("spring.datasource.password"))
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessageContaining("DB_PASSWORD"));
    }

    // ---- @Profile on beans ----

    private ApplicationContextRunner labels() {
        return new ApplicationContextRunner().withUserConfiguration(DevEnvironmentLabel.class, ProdEnvironmentLabel.class);
    }

    @Test
    void devProfileCreatesOnlyTheDevLabel() {
        labels().withPropertyValues("spring.profiles.active=dev").run(ctx ->
                assertThat(ctx.getBeansOfType(EnvironmentLabel.class).values())
                        .extracting(EnvironmentLabel::label).containsExactly("DEV (H2 in-memory)"));
    }

    @Test
    void prodProfileCreatesOnlyTheProdLabel() {
        labels().withPropertyValues("spring.profiles.active=prod").run(ctx ->
                assertThat(ctx.getBeansOfType(EnvironmentLabel.class).values())
                        .extracting(EnvironmentLabel::label).containsExactly("PROD (PostgreSQL)"));
    }

    @Test
    void noProfileCreatesNoLabel() {
        labels().run(ctx -> assertThat(ctx.getBeansOfType(EnvironmentLabel.class)).isEmpty());
    }
}
