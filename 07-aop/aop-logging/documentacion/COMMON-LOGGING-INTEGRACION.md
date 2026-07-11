# Cómo incorporar el commonLogging en un proyecto Spring Boot

> Guía práctica para agregar el aspecto de logging transversal (**commonLogging**) a un
> servicio Spring Boot existente. Al terminar, tu aplicación registrará automáticamente
> REQUEST / RESPONSE / EXCEPTION de sus métodos públicos, sin escribir logging manual.
>
> **Autor:** Maximiliano Rodrigo Soria · maximilianorodrigosoria@gmail.com · +54 9 11 2704-3256 · [LinkedIn](https://www.linkedin.com/in/soriamaximilianorodrigo/)

---

## 0. Qué vas a incorporar

Tres piezas (paquete `shared/logging` de este módulo):

| Pieza | Rol |
|---|---|
| `CommonLoggingAspect` | El aspecto `@Around` que loguea REQUEST/RESPONSE/EXCEPTION. |
| `CommonsLogging` | Anotación opcional para enriquecer la traza (`tag`, `type`, `path`). |
| `AopLoggingProperties` | Propiedades `aop.logging.*` para configurar sin recompilar. |

---

## 1. Agregar la dependencia AOP

**Gradle** (`build.gradle`):

```gradle
implementation 'org.springframework.boot:spring-boot-starter-aop'
```

**Maven** (`pom.xml`):

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

> El starter trae AspectJ y, en Spring Boot, **habilita el auto-proxy por defecto**
> (`@EnableAspectJAutoProxy` es automático). No hace falta configuración extra.

## 2. Habilitar los nombres de parámetros (para ver los argumentos)

Para que el evento REQUEST muestre los nombres reales de los argumentos, compilá con la
opción `-parameters`.

**Gradle:**

```gradle
tasks.withType(JavaCompile).configureEach {
    options.compilerArgs << '-parameters'
}
```

**Maven** (plugin del compilador):

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-compiler-plugin</artifactId>
  <configuration>
    <parameters>true</parameters>
  </configuration>
</plugin>
```

## 3. Copiar las tres clases

Copiá `CommonLoggingAspect`, `CommonsLogging` y `AopLoggingProperties` a un paquete
propio, por ejemplo `com.tuempresa.tuservicio.shared.logging`.

**Importante — ajustá dos referencias al paquete base de tu proyecto:**

1. El **pointcut** en `CommonLoggingAspect`:

   ```java
   @Pointcut("execution(public * com.tuempresa.tuservicio..*.*(..))")
   public void basePackageMethods() {}
   ```

2. La **guarda anti-recursión** (evita interceptar el propio logging):

   ```java
   if (declaringType.startsWith("com.tuempresa.tuservicio.shared.logging")) {
       return joinPoint.proceed();
   }
   ```

## 4. Registrar las propiedades de configuración

Asegurate de que Spring lea `AopLoggingProperties`. Con anotar tu clase principal alcanza:

```java
@SpringBootApplication
@ConfigurationPropertiesScan   // detecta AopLoggingProperties
public class Application { ... }
```

(Alternativa: `@EnableConfigurationProperties(AopLoggingProperties.class)`.)

## 5. Configurar el comportamiento

En `application.yml`:

```yaml
aop:
  logging:
    enabled: true         # sin esto, el aspecto NO se registra
    log-request: true
    log-response: true
    log-exception: true
    max-lines: 40         # tope de líneas de stacktrace por EXCEPTION
```

Todo se puede sobrescribir por variables de entorno (útil por ambiente):
`AOP_LOGGING_ENABLED`, `AOP_LOGGING_LOG_RESPONSE`, etc.

## 6. (Opcional) Enriquecer trazas con la anotación

```java
@CommonsLogging(tag = "ORDER", type = "POST", path = "/api/v1/orders")
public OrderResponse createOrder(CreateOrderCommand command) { ... }
```

Esos metadatos aparecen en la traza y facilitan filtrar en tu agregador de logs
(ELK, Loki, CloudWatch, etc.).

## 7. Verificar

1. Levantá la app.
2. Invocá cualquier endpoint.
3. En la consola deberías ver eventos JSON `"event":"REQUEST"`, `"RESPONSE"` y, ante un
   error, `"EXCEPTION"`.

---

## Buenas prácticas y advertencias

- **Datos sensibles:** el aspecto serializa argumentos y respuestas con `toString()`. Si
  manejás PII o secretos (tarjetas, tokens, contraseñas), **excluí** esos tipos del
  pointcut o enmascará los campos antes de loguear. No actives `log-request`/`log-response`
  a ciegas sobre servicios que mueven datos personales.
- **Self-invocation:** una llamada de un método a otro del **mismo** bean no pasa por el
  proxy y no se loguea. Si lo necesitás, separá la lógica en otro bean.
- **Métodos públicos:** Spring AOP (proxy) solo intercepta métodos `public` invocados
  desde afuera del bean. Métodos `private`/`final` no se interceptan.
- **Rendimiento:** el logging se emite en un hilo aparte (asíncrono) para no penalizar la
  ruta de negocio; aun así, evitá pointcuts excesivamente amplios en rutas de alto tráfico.
- **Resiliencia:** si el propio aspecto fallara, está diseñado para **no** romper la
  ejecución del método original (degrada a ejecutar el método sin loguear).
- **Producción:** considerá bajar `log-request`/`log-response` y dejar solo `log-exception`
  en ambientes productivos con mucho volumen, para controlar el costo de almacenamiento.

## Checklist de integración

- [ ] Dependencia `spring-boot-starter-aop` agregada.
- [ ] Compilación con `-parameters` habilitada.
- [ ] Tres clases copiadas al paquete propio.
- [ ] Pointcut y guarda anti-recursión apuntando a tu paquete base.
- [ ] `@ConfigurationPropertiesScan` (o `@EnableConfigurationProperties`) presente.
- [ ] Bloque `aop.logging.*` en `application.yml`.
- [ ] Verificado en consola: REQUEST / RESPONSE / EXCEPTION.
- [ ] Revisado que no se loguean datos sensibles.
