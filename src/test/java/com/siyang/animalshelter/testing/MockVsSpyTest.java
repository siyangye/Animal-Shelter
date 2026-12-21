package com.siyang.animalshelter.testing;

import com.siyang.animalshelter.component.AnimalNameFormatter;
import com.siyang.animalshelter.component.CertificateByConstructor;
import com.siyang.animalshelter.exception.AnimalNotFoundException;
import com.siyang.animalshelter.repository.AnimalRepository;
import com.siyang.animalshelter.service.AnimalService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Stage 5, step 10d: Mock vs Spy, and doReturn() vs when().thenReturn().
 * Run: ./mvnw test -Dtest=MockVsSpyTest
 *
 * The test subject is AnimalNameFormatter.format("kITTY") -> "Kitty" (look at the class first).
 * A MOCK is a hollow shell: no real code runs. Every method returns a default (null, 0, false, empty).
 * A SPY is a REAL object with a recorder on it: the real code runs, unless you replace one method.
 *
 * Before you write each assertion, WRITE YOUR PREDICTION in a comment first. Then run. Surprises are the lesson.
 * All imports are ready.
 */
@ExtendWith(MockitoExtension.class)
class MockVsSpyTest {

    // TODO(you) 10d-1: this must be a MOCK of AnimalNameFormatter. (Which annotation?)
    @Mock
    AnimalNameFormatter mockFormatter;

    // TODO(you) 10d-2: this must be a SPY. A spy needs a real object to wrap, so the "= new ..." part is already written.
    @Spy
    AnimalNameFormatter spyFormatter = new AnimalNameFormatter();

    @Mock
    AnimalRepository animalRepository;

    @InjectMocks
    AnimalService animalService;

    static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC);

    // 10d-3
    @Test
    @DisplayName("a mock does NOT run the real format()")
    void mockReturnsDefaultsAndRunsNoRealCode() {
        // Prediction: null. A mock is hollow: the real format() does not run, and String defaults to null.
        String result = mockFormatter.format("kITTY");

        assertThat(result).isNull();                 // not "Kitty": no real code ran
        verify(mockFormatter).format("kITTY");       // the call was still recorded, once
    }

    // 10d-4
    @Test
    @DisplayName("a spy DOES run the real format(), and still records the call")
    void spyRunsTheRealCode() {
        // Predict first: what does spyFormatter.format("kITTY") return? return "Kitty"
        // Then: assert it, and verify that format("kITTY") was called once on the spy.
        String result = spyFormatter.format("kITTY");
        assertThat(result).isEqualTo("Kitty");
        verify(spyFormatter).format("kITTY");
    }

    // 10d-5
    @Test
    @DisplayName("a spy can replace the answer for ONE input and keep the real code for the rest")
    void spyCanReplaceOneCase() {
        // Prediction: "kitty" -> "Fake" (replaced), "rEX" -> "Rex" (the real code still runs)
        doReturn("Fake").when(spyFormatter).format("kitty");

        assertThat(spyFormatter.format("kitty")).isEqualTo("Fake");
        assertThat(spyFormatter.format("rEX")).isEqualTo("Rex");
    }

    // 10d-6
    @Test
    @DisplayName("CertificateByConstructor with a spy formatter: the real formatting appears in the text")
    void certificateWithASpy() {
        // Prediction: the real format() runs inside the certificate, so the text has "Kitty"
        CertificateByConstructor certificate = new CertificateByConstructor(spyFormatter, FIXED_CLOCK);

        String text = certificate.certificate("kITTY");

        assertThat(text).isEqualTo("Adoption certificate: Kitty (2026-01-15)");
        verify(spyFormatter).format("kITTY");
    }

    // 10d-7
    @Test
    @DisplayName("CertificateByConstructor with a mock formatter: we control the formatted name")
    void certificateWithAMock() {
        // Prediction: the mock answers "STUB", so the text has "STUB"
        when(mockFormatter.format("kitty")).thenReturn("STUB");
        CertificateByConstructor certificate = new CertificateByConstructor(mockFormatter, FIXED_CLOCK);

        String text = certificate.certificate("kitty");

        assertThat(text).isEqualTo("Adoption certificate: STUB (2026-01-15)");
    }

    // 10d-8
    @Test
    @DisplayName("when(spy.x()).thenReturn() runs the REAL x() while you stub; doReturn().when(spy) does not")
    void whenCallsTheRealMethodOnASpy() {
        List<String> list = spy(new ArrayList<>());   // an EMPTY real list inside a spy

        // Part 1: when(list.get(0)) first RUNS the real get(0) on the empty list -> it throws while we only "set up"
        assertThrows(IndexOutOfBoundsException.class, () -> when(list.get(0)).thenReturn("x"));

        // Part 2: doReturn(...).when(list).get(0) does NOT run the real get(0), so there is no exception
        doReturn("x").when(list).get(0);
        assertThat(list.get(0)).isEqualTo("x");
        assertThat(list).isEmpty();                    // the list is still empty: only the answer was replaced
    }

    // 10d-9
    @Test
    @DisplayName("a void method needs doThrow().when(mock).x(): when(mock.x()) does not compile")
    void doThrowForAVoidMethod() {
        // when(animalRepository.deleteById(1L)) does not compile: when() needs a value, and a void method has none.
        when(animalRepository.existsById(1L)).thenReturn(true);
        doThrow(new IllegalStateException("db down")).when(animalRepository).deleteById(1L);

        assertThrows(IllegalStateException.class, () -> animalService.delete(1L));
    }
}
