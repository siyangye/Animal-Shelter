package com.siyang.animalshelter.notification;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.NoUniqueBeanDefinitionException;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Stage 2, step 7c: two beans of the same type.
 * Each test builds a SMALL Spring context by hand (ApplicationContextRunner), so the real app is not affected.
 */
class NotificationAmbiguityTest {

    static class FakeA implements NotificationService {
        public String send(String to, String message) { return "A"; }
    }

    static class FakeB implements NotificationService {
        public String send(String to, String message) { return "B"; }
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner();

    @Test
    void twoBeansAndNoDefaultFailAtStartup() {
        runner.withBean(FakeA.class).withBean(FakeB.class).withBean(AdoptionNotifier.class)
                .run(ctx -> {
                    assertThat(ctx).hasFailed();
                    assertThat(ctx.getStartupFailure()).hasRootCauseInstanceOf(NoUniqueBeanDefinitionException.class);
                });
    }

    @Test
    void primaryMakesEmailTheDefault() {
        runner.withUserConfiguration(EmailNotificationService.class, SmsNotificationService.class)
                .withBean(AdoptionNotifier.class)
                .run(ctx -> {
                    assertThat(ctx).hasNotFailed();
                    assertThat(ctx.getBean(AdoptionNotifier.class).notifyAdopter("a@x.com", "hi"))
                            .isEqualTo("EMAIL to a@x.com: hi");
                });
    }

    @Test
    void qualifierChoosesSmsEvenWhenEmailIsPrimary() {
        runner.withUserConfiguration(EmailNotificationService.class, SmsNotificationService.class)
                .withBean(UrgentNotifier.class)
                .run(ctx -> {
                    assertThat(ctx).hasNotFailed();
                    assertThat(ctx.getBean(UrgentNotifier.class).notifyUrgent("555", "now"))
                            .isEqualTo("SMS to 555: now");
                });
    }

    @Test
    void objectProviderCanUseAllBeans() {
        runner.withUserConfiguration(EmailNotificationService.class, SmsNotificationService.class)
                .withBean(BroadcastNotifier.class)
                .run(ctx -> assertThat(ctx.getBean(BroadcastNotifier.class).broadcast("x", "m"))
                        .containsExactlyInAnyOrder("EMAIL to x: m", "SMS to x: m"));
    }

    @Test
    void objectProviderStartsEvenWithNoBeans() {
        runner.withBean(BroadcastNotifier.class)
                .run(ctx -> {
                    assertThat(ctx).hasNotFailed();
                    assertThat(ctx.getBean(BroadcastNotifier.class).sendOrNothing("x", "m")).isEqualTo("NO NOTIFIER");
                });
    }

    @Test
    void objectProviderUsesTheDefaultBeanWhenThereIsOne() {
        runner.withUserConfiguration(EmailNotificationService.class, SmsNotificationService.class)
                .withBean(BroadcastNotifier.class)
                .run(ctx -> assertThat(ctx.getBean(BroadcastNotifier.class).sendOrNothing("x", "m"))
                        .isEqualTo("EMAIL to x: m"));
    }
}
