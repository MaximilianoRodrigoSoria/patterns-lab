package com.ar.laboratory.saga.engine;

import com.ar.laboratory.saga.steps.ReserveInventoryStep;
import com.ar.laboratory.saga.steps.ReservePaymentStep;
import com.ar.laboratory.saga.steps.ScheduleShippingStep;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica la mecánica del patrón: caso feliz sin compensación, y fallo a mitad de camino
 * que compensa en orden inverso solo los pasos ya completados.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class SagaOrchestratorTest {

    private final SagaOrchestrator orchestrator = new SagaOrchestrator(List.of(
            new ReservePaymentStep(), new ReserveInventoryStep(), new ScheduleShippingStep()));

    @Test
    void casoFelizConfirmaSinCompensar() {
        SagaResult result = orchestrator.run(new SagaContext("ORD-1", 1500, 3, null));

        assertThat(result.status()).isEqualTo("CONFIRMED");
        assertThat(result.failedStep()).isNull();
        assertThat(result.trace()).anyMatch(t -> t.contains("Pago reservado"));
        assertThat(result.trace()).anyMatch(t -> t.contains("Inventario reservado"));
        assertThat(result.trace()).anyMatch(t -> t.contains("Envio agendado"));
        assertThat(result.trace()).noneMatch(t -> t.contains("COMPENSACION"));
    }

    @Test
    void falloEnInventarioCompensaSoloElPago() {
        SagaResult result = orchestrator.run(new SagaContext("ORD-2", 1500, 3, "inventory"));

        assertThat(result.status()).isEqualTo("REVERTED");
        assertThat(result.failedStep()).isEqualTo("inventory");
        // El pago se había completado: se compensa. El envío nunca se ejecutó.
        assertThat(result.trace()).anyMatch(t -> t.contains("COMPENSACION: pago reembolsado"));
        assertThat(result.trace()).noneMatch(t -> t.contains("Envio agendado"));
        assertThat(result.trace()).noneMatch(t -> t.contains("inventario liberado"));
    }

    @Test
    void falloEnEnvioCompensaInventarioYPagoEnOrdenInverso() {
        SagaResult result = orchestrator.run(new SagaContext("ORD-3", 1500, 3, "shipping"));

        assertThat(result.status()).isEqualTo("REVERTED");
        assertThat(result.failedStep()).isEqualTo("shipping");
        List<String> trace = result.trace();
        int idxInv = indexOfContains(trace, "inventario liberado");
        int idxPay = indexOfContains(trace, "pago reembolsado");
        // Compensación en orden inverso: primero inventario, luego pago.
        assertThat(idxInv).isGreaterThanOrEqualTo(0);
        assertThat(idxPay).isGreaterThan(idxInv);
    }

    private int indexOfContains(List<String> trace, String needle) {
        for (int i = 0; i < trace.size(); i++) {
            if (trace.get(i).contains(needle)) {
                return i;
            }
        }
        return -1;
    }
}
