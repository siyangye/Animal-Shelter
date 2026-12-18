package com.siyang.animalshelter.spring;

import com.siyang.animalshelter.component.AnimalNameFormatter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.time.Clock;

import static org.assertj.core.api.Assertions.assertThat;

/** Stage 2, step 7a: two ways to create a bean. */
@SpringBootTest
class BeanCreationTest {

    @Autowired
    ApplicationContext ctx;

    @Test
    void formatterIsBeanFromComponentScanning() {
        assertThat(ctx.containsBean("animalNameFormatter")).isTrue();
        assertThat(ctx.getBean(AnimalNameFormatter.class)).isNotNull();
    }

    @Test
    void formatterFormatsNames() {
        AnimalNameFormatter f = ctx.getBean(AnimalNameFormatter.class);
        assertThat(f.format("kITTY")).isEqualTo("Kitty");
        assertThat(f.format("buddy")).isEqualTo("Buddy");
        assertThat(f.format("")).isEqualTo("");
        assertThat(f.format(null)).isNull();
    }

    @Test
    void clockIsBeanFromBeanMethod() {
        assertThat(ctx.containsBean("clock")).isTrue();
        assertThat(ctx.getBean(Clock.class).getZone().getId()).isEqualTo("Z");
    }

    @Test
    void beansAreSingletonsByDefault() {
        assertThat(ctx.getBean(AnimalNameFormatter.class))
                .isSameAs(ctx.getBean(AnimalNameFormatter.class));
        assertThat(ctx.getBean(Clock.class)).isSameAs(ctx.getBean(Clock.class));
    }
}
