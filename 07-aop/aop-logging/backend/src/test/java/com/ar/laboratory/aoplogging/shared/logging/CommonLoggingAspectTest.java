package com.ar.laboratory.aoplogging.shared.logging;

import com.ar.laboratory.aoplogging.example.GreetingResponse;
import com.ar.laboratory.aoplogging.example.GreetingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;

import java.time.Duration;

/**
 * Verifica que el commonLogging emite REQUEST/RESPONSE en el caso feliz y EXCEPTION
 * ante un error, todo sin logging manual en el service.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest(properties = {
        "aop.logging.enabled=true",
        "aop.logging.log-request=true",
        "aop.logging.log-response=true",
        "aop.logging.log-exception=true"
})
@ExtendWith(OutputCaptureExtension.class)
class CommonLoggingAspectTest {

    @Autowired
    private GreetingService greetingService;

    @Test
    void logueaRequestYResponseEnCasoFeliz(CapturedOutput output) {
        GreetingResponse response = greetingService.greet("Maxi");

        assertThat(response.message()).contains("Maxi");
        await().atMost(Duration.ofSeconds(2)).untilAsserted(() -> {
            assertThat(output.getOut()).contains("\"event\":\"REQUEST\"");
            assertThat(output.getOut()).contains("\"event\":\"RESPONSE\"");
        });
    }

    @Test
    void logueaExceptionCuandoElNombreEsInvalido(CapturedOutput output) {
        assertThatThrownBy(() -> greetingService.greet(""))
                .isInstanceOf(IllegalArgumentException.class);

        await().atMost(Duration.ofSeconds(2)).untilAsserted(() ->
                assertThat(output.getOut()).contains("\"event\":\"EXCEPTION\""));
    }
}
