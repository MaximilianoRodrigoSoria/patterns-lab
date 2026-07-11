package com.ar.laboratory.metaprogramming;

import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Corazón de la demo: usa <b>reflection</b> para inspeccionar una clase en runtime y armar su
 * "schema" a partir de la anotación {@link Describe}, además de <b>invocar un método por su
 * nombre</b> (sin conocerlo en tiempo de compilación).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class Introspector {

    /** Descubre por reflexión la estructura anotada de una clase (schema dinámico). */
    public ClassSchema describe(Class<?> type) {
        // Descripción a nivel de tipo (si tiene @Describe).
        Describe onType = type.getAnnotation(Describe.class);
        String typeDesc = onType != null ? onType.value() : null;

        List<FieldInfo> fields = new ArrayList<>();
        for (Field f : type.getDeclaredFields()) {
            Describe d = f.getAnnotation(Describe.class);
            fields.add(new FieldInfo(
                    f.getName(),
                    f.getType().getSimpleName(),
                    d != null ? d.value() : null,
                    d != null && d.sensitive()));
        }

        List<MethodInfo> methods = new ArrayList<>();
        for (Method m : type.getDeclaredMethods()) {
            Describe d = m.getAnnotation(Describe.class);
            if (d != null) {   // solo los métodos anotados forman parte del "schema"
                methods.add(new MethodInfo(m.getName(), m.getReturnType().getSimpleName(), d.value()));
            }
        }
        return new ClassSchema(type.getSimpleName(), typeDesc, fields, methods);
    }

    /**
     * Invoca por reflexión un método sin argumentos de una instancia, buscándolo por nombre.
     * Es "dynamic dispatch": el nombre del método puede venir de datos (config, request), no del
     * código compilado.
     */
    public Object invokeNoArg(Object target, String methodName) throws ReflectiveOperationException {
        Method m = target.getClass().getMethod(methodName);
        return m.invoke(target);
    }

    /** Schema descubierto de una clase. */
    public record ClassSchema(String type, String description, List<FieldInfo> fields, List<MethodInfo> methods) {}

    /** Metadata de un campo. */
    public record FieldInfo(String name, String type, String description, boolean sensitive) {}

    /** Metadata de un método anotado. */
    public record MethodInfo(String name, String returns, String description) {}
}
