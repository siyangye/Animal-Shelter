package com.siyang.animalshelter.spring;

import com.siyang.animalshelter.component.AnimalNameFormatter;
import com.siyang.animalshelter.component.CertificateByConstructor;
import com.siyang.animalshelter.component.CertificateByField;
import com.siyang.animalshelter.component.CertificateBySetter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Stage 2, step 7b: three ways to inject a dependency. */
@SpringBootTest
class DependencyInjectionTest {

    @Autowired
    ApplicationContext ctx;

    private final Clock fixed = Clock.fixed(Instant.parse("2020-01-02T10:00:00Z"), ZoneOffset.UTC);

    private String expectedToday(String name) {
        return "Adoption certificate: " + name + " (" + LocalDate.now(ctx.getBean(Clock.class)) + ")";
    }

    // ---- Spring injects all three ----

    @Test
    void springInjectsConstructorVersion() {
        assertThat(ctx.getBean(CertificateByConstructor.class).certificate("buddy")).isEqualTo(expectedToday("Buddy"));
    }

    @Test
    void springInjectsSetterVersion() {
        assertThat(ctx.getBean(CertificateBySetter.class).certificate("buddy")).isEqualTo(expectedToday("Buddy"));
    }

    @Test
    void springInjectsFieldVersion() {
        assertThat(ctx.getBean(CertificateByField.class).certificate("buddy")).isEqualTo(expectedToday("Buddy"));
    }

    // ---- Testability: can we use the class WITHOUT Spring? ----

    @Test
    void constructorVersionWorksWithoutSpring() {
        var c = new CertificateByConstructor(new AnimalNameFormatter(), fixed);
        assertThat(c.certificate("kITTY")).isEqualTo("Adoption certificate: Kitty (2020-01-02)");
    }

    @Test
    void setterVersionNeedsTheSettersCalled() {
        var c = new CertificateBySetter();
        assertThatThrownBy(() -> c.certificate("kitty")).isInstanceOf(NullPointerException.class);
        c.setFormatter(new AnimalNameFormatter());
        c.setClock(fixed);
        assertThat(c.certificate("kitty")).isEqualTo("Adoption certificate: Kitty (2020-01-02)");
    }

    @Test
    void fieldVersionCannotBeBuiltWithoutSpring() {
        var c = new CertificateByField();   // there is no way to give it a formatter or a clock
        assertThatThrownBy(() -> c.certificate("kitty")).isInstanceOf(NullPointerException.class);
    }

    // ---- Immutability ----

    @Test
    void constructorVersionHasOnlyFinalFields() {
        Field[] fields = CertificateByConstructor.class.getDeclaredFields();
        assertThat(fields).hasSize(2);
        for (Field f : fields) {
            assertThat(Modifier.isFinal(f.getModifiers())).as("field " + f.getName() + " is final").isTrue();
        }
    }
}
