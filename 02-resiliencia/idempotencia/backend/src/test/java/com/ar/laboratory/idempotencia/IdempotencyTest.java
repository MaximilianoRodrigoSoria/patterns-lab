package com.ar.laboratory.idempotencia;

import com.ar.laboratory.idempotencia.PaymentService.PaymentResult;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifica que repetir el pago con la misma Idempotency-Key devuelve el mismo resultado sin
 * cobrar de nuevo, y que claves distintas generan pagos distintos.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class IdempotencyTest {

    private final PaymentService service = new PaymentService();

    @Test
    void mismaClaveDevuelveElMismoResultadoSinCobrarDeNuevo() {
        PaymentResult first = service.pay("abc-123", 1500);
        PaymentResult second = service.pay("abc-123", 1500);

        assertThat(first.replayed()).isFalse();
        assertThat(second.replayed()).isTrue();
        assertThat(second.paymentId()).isEqualTo(first.paymentId()); // no hay doble cobro
    }

    @Test
    void clavesDistintasGeneranPagosDistintos() {
        PaymentResult a = service.pay("k1", 1000);
        PaymentResult b = service.pay("k2", 1000);
        assertThat(b.paymentId()).isNotEqualTo(a.paymentId());
    }

    @Test
    void exigeLaClaveDeIdempotencia() {
        assertThatThrownBy(() -> service.pay("  ", 1000))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
