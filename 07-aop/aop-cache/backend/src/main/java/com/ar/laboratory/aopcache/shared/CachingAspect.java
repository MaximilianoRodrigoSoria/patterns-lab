package com.ar.laboratory.aopcache.shared;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Aspecto de cache: intercepta los metodos anotados con {@link Cacheable} y envuelve su
 * ejecucion con un advice {@code @Around}.
 *
 * <p>Construye una clave con el namespace + los argumentos. Si la clave ya esta en el
 * {@code ConcurrentHashMap} devuelve el valor cacheado (HIT) sin llamar a
 * {@code joinPoint.proceed()}; si no, ejecuta el metodo, guarda el resultado (MISS) y lo
 * devuelve. Asi la logica de cache vive una sola vez, fuera del codigo de negocio.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Aspect
@Component
@ConditionalOnProperty(name = "aop.cache.enabled", havingValue = "true", matchIfMissing = false)
public class CachingAspect {

    private static final Logger log = LoggerFactory.getLogger(CachingAspect.class);

    private final Map<String, Object> cache = new ConcurrentHashMap<>();
    private final AtomicLong hits = new AtomicLong();
    private final AtomicLong misses = new AtomicLong();

    @Around("@annotation(cacheable)")
    public Object cacheAround(ProceedingJoinPoint joinPoint, Cacheable cacheable) throws Throwable {
        String key = buildKey(joinPoint, cacheable);

        Object cached = cache.get(key);
        if (cached != null) {
            hits.incrementAndGet();
            log.info("CACHE HIT  [{}] -> no se ejecuta el metodo", key);
            return cached;
        }

        misses.incrementAndGet();
        log.info("CACHE MISS [{}] -> ejecuta el metodo y guarda el resultado", key);
        Object result = joinPoint.proceed();
        if (result != null) {
            cache.put(key, result);
        }
        return result;
    }

    private String buildKey(ProceedingJoinPoint joinPoint, Cacheable cacheable) {
        String method = ((MethodSignature) joinPoint.getSignature()).getName();
        String ns = cacheable.namespace().isBlank() ? method : cacheable.namespace();
        return ns + "::" + Arrays.deepToString(joinPoint.getArgs());
    }

    public long getHits() {
        return hits.get();
    }

    public long getMisses() {
        return misses.get();
    }

    public int getEntries() {
        return cache.size();
    }
}
