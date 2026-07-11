package com.ar.laboratory.aoplogging.shared.logging;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * commonLogging: aspecto transversal que registra REQUEST, RESPONSE y EXCEPTION de
 * todos los metodos publicos del paquete base, sin ensuciar el codigo de negocio.
 *
 * <p>Es un ejemplo didactico y auto-contenido del patron AOP: el logging es una
 * <em>cross-cutting concern</em> (preocupacion transversal) que se implementa una sola
 * vez en un {@code @Aspect} y se aplica por un {@code pointcut}, en lugar de repetir
 * {@code log.info(...)} en cada clase.</p>
 *
 * <p>Se activa solo si {@code aop.logging.enabled=true}. Todo el detalle (que eventos
 * loguear, cuantas lineas de stacktrace) es configurable por propiedades
 * {@code aop.logging.*}. El logging se emite de forma asincrona y, si el propio aspecto
 * fallara, nunca impide la ejecucion del metodo original.</p>
 *
 * Basado en el aspecto productivo {@code Aspects} de msb-universal-co, adaptado a Java 21.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Aspect
@Component
@ConditionalOnProperty(name = "aop.logging.enabled", havingValue = "true", matchIfMissing = false)
public class CommonLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(CommonLoggingAspect.class);

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AopLoggingProperties props;

    public CommonLoggingAspect(AopLoggingProperties props) {
        this.props = props;
    }

    /** Pointcut: todos los metodos publicos del paquete base de la aplicacion. */
    @Pointcut("execution(public * com.ar.laboratory.aoplogging..*.*(..))")
    public void basePackageMethods() {
    }

    /**
     * Advice de tipo Around: envuelve la ejecucion del metodo para poder loguear
     * antes (REQUEST), despues (RESPONSE) y ante un fallo (EXCEPTION).
     */
    @Around("basePackageMethods()")
    public Object aroundAdvice(ProceedingJoinPoint joinPoint) throws Throwable {
        // Evitamos recursion infinita: no interceptamos el propio paquete de logging.
        String declaringType = joinPoint.getSignature().getDeclaringTypeName();
        if (declaringType.startsWith("com.ar.laboratory.aoplogging.shared.logging")) {
            return joinPoint.proceed();
        }
        try {
            if (props.isLogRequest()) {
                logAsync(buildLog("REQUEST", joinPoint, null, null));
            }

            Object result;
            try {
                result = joinPoint.proceed();
            } catch (Exception ex) {
                if (props.isLogException()) {
                    logAsync(buildLog("EXCEPTION", joinPoint, null, ex));
                }
                throw ex;
            }

            if (props.isLogResponse()) {
                logAsync(buildLog("RESPONSE", joinPoint, result, null));
            }
            return result;
        } catch (Throwable aspectFailure) {
            // Regla de oro: si el aspecto falla, la logica de negocio no debe romperse.
            log.warn("commonLogging fallo, se continua con la ejecucion original", aspectFailure);
            return joinPoint.proceed();
        }
    }

    private String buildLog(String event, JoinPoint joinPoint, Object response, Exception ex) {
        try {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("timestamp", LocalDateTime.now().toString());
            data.put("level", "EXCEPTION".equals(event) ? "ERROR" : "INFO");
            data.put("event", event);
            data.put("class", joinPoint.getSignature().getDeclaringTypeName());
            data.put("method", joinPoint.getSignature().getName());

            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            enrichWithAnnotation(signature, data);

            if ("REQUEST".equals(event)) {
                data.put("arguments", buildArguments(signature, joinPoint.getArgs()));
            }
            if ("RESPONSE".equals(event)) {
                data.put("response", safeToString(response));
            }
            if ("EXCEPTION".equals(event) && ex != null) {
                data.put("exceptionClass", ex.getClass().getSimpleName());
                data.put("exceptionMessage", ex.getMessage());
                data.put("stackTrace", stackTrace(ex));
            }
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            return String.format("[%s] %s.%s - %s", LocalDateTime.now(),
                    joinPoint.getSignature().getDeclaringTypeName(),
                    joinPoint.getSignature().getName(), event);
        }
    }

    private void enrichWithAnnotation(MethodSignature signature, Map<String, Object> data) {
        Method method = signature.getMethod();
        CommonsLogging annotation = method.getAnnotation(CommonsLogging.class);
        if (annotation != null) {
            if (!annotation.tag().isBlank()) {
                data.put("tag", annotation.tag());
            }
            if (!annotation.type().isBlank()) {
                data.put("type", annotation.type());
            }
            if (!annotation.path().isBlank()) {
                data.put("path", annotation.path());
            }
        }
    }

    private Map<String, String> buildArguments(MethodSignature signature, Object[] values) {
        Map<String, String> args = new LinkedHashMap<>();
        String[] names = signature.getParameterNames();
        if (names != null && values != null) {
            for (int i = 0; i < Math.min(names.length, values.length); i++) {
                args.put(names[i], safeToString(values[i]));
            }
        }
        return args;
    }

    private void logAsync(String message) {
        try {
            executor.submit(() -> log.info(message));
        } catch (Exception e) {
            log.info(message);
        }
    }

    private String safeToString(Object obj) {
        try {
            return obj != null ? obj.toString() : "null";
        } catch (Exception e) {
            return "<error-al-serializar>";
        }
    }

    private String stackTrace(Exception ex) {
        try {
            StringWriter sw = new StringWriter();
            ex.printStackTrace(new PrintWriter(sw));
            return sw.toString().lines()
                    .limit(props.getMaxLines())
                    .reduce((a, b) -> a + " | " + b)
                    .orElse(ex.getMessage());
        } catch (Exception e) {
            return ex.getMessage();
        }
    }

    @PreDestroy
    public void shutdown() {
        try {
            executor.shutdown();
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
