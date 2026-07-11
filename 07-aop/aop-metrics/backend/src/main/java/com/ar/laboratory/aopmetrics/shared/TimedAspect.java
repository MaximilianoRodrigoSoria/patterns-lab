package com.ar.laboratory.aopmetrics.shared;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Aspecto de metricas: intercepta los metodos anotados con {@link Timed}, los cronometra
 * con un advice {@code @Around} y registra el resultado en el {@link MetricsRegistry}.
 *
 * <p>Mide incluso cuando el metodo lanza excepcion (bloque {@code finally}), asi el conteo
 * refleja todas las invocaciones. El negocio queda limpio de {@code System.nanoTime()}.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Aspect
@Component
@ConditionalOnProperty(name = "aop.metrics.enabled", havingValue = "true", matchIfMissing = false)
public class TimedAspect {

    private static final Logger log = LoggerFactory.getLogger(TimedAspect.class);

    private final MetricsRegistry registry;

    public TimedAspect(MetricsRegistry registry) {
        this.registry = registry;
    }

    @Around("@annotation(timed)")
    public Object measure(ProceedingJoinPoint joinPoint, Timed timed) throws Throwable {
        String metric = timed.value().isBlank() ? defaultName(joinPoint) : timed.value();
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long millis = (System.nanoTime() - start) / 1_000_000;
            registry.record(metric, millis);
            log.info("TIMED [{}] tardo {} ms", metric, millis);
        }
    }

    private String defaultName(ProceedingJoinPoint joinPoint) {
        MethodSignature sig = (MethodSignature) joinPoint.getSignature();
        return sig.getDeclaringType().getSimpleName() + "#" + sig.getName();
    }
}
