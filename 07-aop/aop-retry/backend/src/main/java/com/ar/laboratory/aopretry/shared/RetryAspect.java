package com.ar.laboratory.aopretry.shared;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Aspecto de reintentos: intercepta los metodos anotados con {@link Retryable} y los
 * ejecuta dentro de un bucle con advice {@code @Around}.
 *
 * <p>Ante una excepcion espera un backoff creciente y reintenta hasta {@code maxAttempts}.
 * Si el ultimo intento tambien falla, re-lanza la excepcion para que el llamador la vea
 * (se traduce a 500). La politica de reintento vive una sola vez aca, no repartida por el
 * codigo de negocio: esa es la promesa del patron AOP.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Aspect
@Component
@ConditionalOnProperty(name = "aop.retry.enabled", havingValue = "true", matchIfMissing = false)
public class RetryAspect {

    private static final Logger log = LoggerFactory.getLogger(RetryAspect.class);

    private final RetryLog retryLog;

    public RetryAspect(RetryLog retryLog) {
        this.retryLog = retryLog;
    }

    @Around("@annotation(retryable)")
    public Object retry(ProceedingJoinPoint joinPoint, Retryable retryable) throws Throwable {
        String method = ((MethodSignature) joinPoint.getSignature()).getName();
        int max = Math.max(1, retryable.maxAttempts());
        Throwable last = null;

        for (int attempt = 1; attempt <= max; attempt++) {
            try {
                Object result = joinPoint.proceed();
                retryLog.add(method, attempt, max, "OK");
                log.info("RETRY [{}] intento {}/{}: OK", method, attempt, max);
                return result;
            } catch (Exception ex) {
                last = ex;
                retryLog.add(method, attempt, max, "FAIL: " + ex.getMessage());
                log.warn("RETRY [{}] intento {}/{}: fallo ({})", method, attempt, max, ex.getMessage());
                if (attempt < max) {
                    sleep(retryable.backoffMillis() * attempt);
                }
            }
        }
        log.error("RETRY [{}] agoto los {} intentos, se re-lanza el ultimo error", method, max);
        throw last;
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
