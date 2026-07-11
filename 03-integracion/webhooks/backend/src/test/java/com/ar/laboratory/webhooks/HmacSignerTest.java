package com.ar.laboratory.webhooks;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que la firma HMAC valida el payload correcto y rechaza uno alterado o con secreto
 * distinto (autenticidad + integridad).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class HmacSignerTest {

    private final HmacSigner signer = new HmacSigner();

    @Test
    void firmaYVerificaElMismoPayload() {
        String payload = "{\"event\":\"order.paid\"}";
        String sig = signer.sign(payload, "s3cr3t");
        assertThat(signer.verify(payload, "s3cr3t", sig)).isTrue();
    }

    @Test
    void rechazaPayloadAlteradoOSecretoDistinto() {
        String sig = signer.sign("{\"amount\":100}", "s3cr3t");
        assertThat(signer.verify("{\"amount\":999}", "s3cr3t", sig)).isFalse(); // payload alterado
        assertThat(signer.verify("{\"amount\":100}", "otro", sig)).isFalse();    // secreto distinto
    }
}
