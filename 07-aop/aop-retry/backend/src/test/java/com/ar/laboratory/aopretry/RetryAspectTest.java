package com.ar.laboratory.aopretry;

import com.ar.laboratory.aopretry.example.PaymentReceipt;
import com.ar.laboratory.aopretry.example.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifica que el aspecto reintenta: con 2 fallos previos aprueba al 3er intento, y cuando
 * los fallos superan maxAttempts (3) la excepcion se propaga. Sin bucle de retry en el negocio.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest(properties = {"aop.retry.enabled=true"})
class RetryAspectTest {

    @Autowired
    private PaymentService paymentService;

    @Test
    void apruebaTrasReintentosCuandoLosFallosCabenEnMaxAttempts() {
        PaymentReceipt receipt = paymentService.charge("PAY-1", 2);
        assertThat(receipt.status()).isEqualTo("APPROVED");
        assertThat(receipt.attemptThatSucceeded()).isEqualTo(3);
    }

    @Test
    void propagaElErrorCuandoSeAgotanLosIntentos() {
        assertThatThrownBy(() -> paymentService.charge("PAY-2", 5))
                .isInstanceOf(IllegalStateException.class);
    }
}
