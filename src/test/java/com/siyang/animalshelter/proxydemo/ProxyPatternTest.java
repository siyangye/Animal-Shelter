package com.siyang.animalshelter.proxydemo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Stage 6, step 11a: the Proxy design pattern. Plain Java, no Spring.
 * Run: ./mvnw test -Dtest=ProxyPatternTest
 *
 * You write: LoggingFeeCalculatorProxy (11a-1), LoggingInvocationHandler (11a-2), Proxies.logging (11a-3).
 * This file is the judge. It does not need changes, except the two prediction lines in 11a-6 (marked).
 */
class ProxyPatternTest {

    final List<String> log = new ArrayList<>();
    final FeeCalculator real = new RealFeeCalculator();

    // ---- 11a-1: the hand-written proxy ----

    @Test
    @DisplayName("11a-1 a hand-written proxy gives the same answer and writes the log around the call")
    void handWrittenProxyDelegatesAndLogs() {
        FeeCalculator proxy = new LoggingFeeCalculatorProxy(real, log);

        assertEquals(50, proxy.feeFor("Cat", 2));

        assertThat(log).containsExactly("before feeFor", "after feeFor");
    }

    @Test
    @DisplayName("11a-1 a hand-written proxy rethrows the SAME exception and logs the failure")
    void handWrittenProxyRethrows() {
        FeeCalculator proxy = new LoggingFeeCalculatorProxy(real, log);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> proxy.feeFor("Cat", -1));

        assertThat(e).hasMessage("age must be 0 or more");
        assertThat(log).containsExactly("before feeFor", "failed feeFor");
    }

    // ---- 11a-2 / 11a-3: the dynamic proxy ----

    @Test
    @DisplayName("11a-3 a dynamic proxy logs ANY method of the interface, with no extra class per method")
    void dynamicProxyLogsEveryMethod() {
        FeeCalculator proxy = Proxies.logging(real, log);

        assertEquals(100, proxy.feeFor("Dog", 0));        // Dog 80 + 20 for a puppy
        assertEquals(130, proxy.totalFor(List.of("Cat", "Dog"), 2));

        assertThat(log).startsWith("before feeFor", "after feeFor", "before totalFor");
    }

    @Test
    @DisplayName("11a-2 the dynamic proxy shows the ORIGINAL exception, not InvocationTargetException")
    void dynamicProxyRethrowsTheOriginalException() {
        FeeCalculator proxy = Proxies.logging(real, log);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> proxy.feeFor("Fish", 1));

        assertThat(e).hasMessage("Unknown species: Fish");
        assertThat(log).containsExactly("before feeFor", "failed feeFor");
    }

    @Test
    @DisplayName("11a-5 the proxy is NOT the real object")
    void theProxyIsADifferentObject() {
        FeeCalculator proxy = Proxies.logging(real, log);

        assertThat(Proxy.isProxyClass(proxy.getClass())).isTrue();
        assertThat(proxy).isNotSameAs(real);
        assertThat(proxy).isNotInstanceOf(RealFeeCalculator.class);   // so you cannot cast it to the real class
        assertThat(proxy).isInstanceOf(FeeCalculator.class);          // but it IS the interface
    }

    // ---- 11a-6: the self-invocation trap (the same trap hits @Transactional and AOP in Spring) ----

    @Test
    @DisplayName("11a-6 a call from INSIDE the real object does not go through the proxy")
    void selfInvocationIsNotIntercepted() {
        FeeCalculator proxy = Proxies.logging(real, log);

        proxy.totalFor(List.of("Cat", "Dog"), 2);

        // totalFor() calls this.feeFor() twice. Look at RealFeeCalculator.totalFor.
        // TODO(you) 11a-6: PREDICT the log before you run. How many "before feeFor" lines are there: 0, 1 or 2?
        //   Fill in the expected list. Words: "before totalFor", "after totalFor", "before feeFor", "after feeFor".
        List<String> expected = List.of();

        assertThat(log).containsExactlyElementsOf(expected);
    }
}
