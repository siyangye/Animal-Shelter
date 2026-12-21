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
    AnimalNameFormatter mockFormatter;

    // TODO(you) 10d-2: this must be a SPY. A spy needs a real object to wrap, so the "= new ..." part is already written.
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
        // Predict first: what does mockFormatter.format("kITTY") return?  "Kitty"? null? ""?
        // Then: assert it, and verify that format("kITTY") was called once on the mock.
        fail("TODO 10d-3");
    }

    // 10d-4
    @Test
    @DisplayName("a spy DOES run the real format(), and still records the call")
    void spyRunsTheRealCode() {
        // Predict first: what does spyFormatter.format("kITTY") return?
        // Then: assert it, and verify that format("kITTY") was called once on the spy.
        fail("TODO 10d-4");
    }

    // 10d-5
    @Test
    @DisplayName("a spy can replace the answer for ONE input and keep the real code for the rest")
    void spyCanReplaceOneCase() {
        // Given: doReturn("Fake").when(spyFormatter).format("kitty")
        // Then:  format("kitty") is "Fake", but format("rEX") is still "Rex" (real code)
        // Think: why doReturn(...).when(spy) here, and not when(spy.format(...)).thenReturn(...)? (10d-8 shows it.)
        fail("TODO 10d-5");
    }

    // 10d-6
    @Test
    @DisplayName("CertificateByConstructor with a spy formatter: the real formatting appears in the text")
    void certificateWithASpy() {
        // Given: new CertificateByConstructor(spyFormatter, FIXED_CLOCK)
        // When:  certificate("kITTY")
        // Then:  "Adoption certificate: Kitty (2026-01-15)"  and the spy was asked to format "kITTY"
        fail("TODO 10d-6");
    }

    // 10d-7
    @Test
    @DisplayName("CertificateByConstructor with a mock formatter: we control the formatted name")
    void certificateWithAMock() {
        // Given: when(mockFormatter.format("kitty")).thenReturn("STUB")      new CertificateByConstructor(mockFormatter, FIXED_CLOCK)
        // When:  certificate("kitty")
        // Then:  "Adoption certificate: STUB (2026-01-15)"
        // Think: when would you prefer the mock here, and when the spy of 10d-6?
        fail("TODO 10d-7");
    }

    // 10d-8
    @Test
    @DisplayName("when(spy.x()).thenReturn() runs the REAL x() while you stub; doReturn().when(spy) does not")
    void whenCallsTheRealMethodOnASpy() {
        // Given: List<String> list = spy(new ArrayList<>());     (an EMPTY real list wrapped in a spy)
        // Part 1: assertThrows(IndexOutOfBoundsException.class, () -> when(list.get(0)).thenReturn("x"));
        //         Predict first: why does the exception happen while you are only "setting up"?
        // Part 2: doReturn("x").when(list).get(0);   then assert list.get(0) is "x"   (the list is still empty!)
        fail("TODO 10d-8");
    }

    // 10d-9
    @Test
    @DisplayName("a void method needs doThrow().when(mock).x(): when(mock.x()) does not compile")
    void doThrowForAVoidMethod() {
        // Background: AnimalRepository.deleteById(id) returns void. Try writing  when(animalRepository.deleteById(1L))...  and read the compile error.
        // Given: existsById(1L) returns true; deleteById(1L) THROWS new IllegalStateException("db down")  (use doThrow)
        // When/Then: assertThrows(IllegalStateException.class, () -> animalService.delete(1L))
        fail("TODO 10d-9");
    }
}
