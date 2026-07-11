package com.ar.laboratory.aopsecurity.shared;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * Aspecto de control de acceso: intercepta los metodos anotados con {@link RequiresRole}
 * y, ANTES de ejecutarlos ({@code @Before}), compara el rol actual contra el exigido.
 *
 * <p>Si el rol no coincide lanza {@link AccessDeniedException} (HTTP 403) y el metodo de
 * negocio jamas se ejecuta. La verificacion vive una sola vez aca, en lugar de repetirse
 * en cada controller/service: esa es la ganancia del patron AOP para una preocupacion
 * transversal como la autorizacion.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Aspect
@Component
@ConditionalOnProperty(name = "aop.security.enabled", havingValue = "true", matchIfMissing = false)
public class RequiresRoleAspect {

    private static final Logger log = LoggerFactory.getLogger(RequiresRoleAspect.class);

    /**
     * Advice @Before sobre cualquier metodo anotado con @RequiresRole. El pointcut usa
     * {@code @annotation(...)} para seleccionar solo esos join points y ademas vincular
     * la instancia de la anotacion como argumento del advice.
     */
    @Before("@annotation(requiresRole)")
    public void checkRole(JoinPoint joinPoint, RequiresRole requiresRole) {
        String required = requiresRole.value();
        String current = CurrentRole.get();
        String method = ((MethodSignature) joinPoint.getSignature()).getMethod().getName();

        if (current == null || !current.equalsIgnoreCase(required)) {
            log.warn("Acceso DENEGADO a {}: requiere rol '{}', rol actual '{}'", method, required, current);
            throw new AccessDeniedException(
                    "Acceso denegado: se requiere el rol '" + required + "' (rol actual: '" + current + "')");
        }
        log.info("Acceso PERMITIDO a {}: rol '{}' cumple con '{}'", method, current, required);
    }

    /** Utilidad para leer la anotacion tambien a nivel de clase (no usada por el advice principal). */
    static RequiresRole find(Method method) {
        RequiresRole onMethod = method.getAnnotation(RequiresRole.class);
        return onMethod != null ? onMethod : method.getDeclaringClass().getAnnotation(RequiresRole.class);
    }
}
