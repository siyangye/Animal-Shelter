package com.siyang.animalshelter.lifecycle;

import org.springframework.beans.factory.config.BeanPostProcessor;

/**
 * A BeanPostProcessor sees EVERY bean, one by one, before and after its init step.
 * Spring itself uses this to add proxies (for @Transactional and AOP, later stages).
 * It is not a @Component: if it were, it would run for every bean in the real app.
 */
public class LoggingBeanPostProcessor implements BeanPostProcessor {

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) {
        // This method sees EVERY bean, so we react only to the demo bean. Other beans pass through unchanged.
        if (bean instanceof LifecycleDemoBean) {
            LifecycleRecorder.record("3 BeanPostProcessor before init");
        }
        return bean;   // ALWAYS return the bean (returning null would remove it from the context)
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        // if the bean is a LifecycleDemoBean, record "5 BeanPostProcessor after init". Return the bean.
        if (bean instanceof LifecycleDemoBean) {
            LifecycleRecorder.record("5 BeanPostProcessor after init");
        }
        return bean;
    }
}
