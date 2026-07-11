package com.ar.laboratory.pessimisticlock;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifica el patrón: una butaca solo se reserva una vez y, ante dos reservas concurrentes sobre
 * la misma butaca, el bloqueo pesimista serializa el acceso y exactamente una gana.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest
class PessimisticLockTest {

    @Autowired
    private SeatService service;

    @Autowired
    private SeatRepository seats;

    @Test
    void reservaUnaButacaLibre() {
        seats.save(new Seat("T1", "Test"));

        Seat reserved = service.reserve("T1", "Maxi");

        assertThat(reserved.isReserved()).isTrue();
        assertThat(reserved.getReservedBy()).isEqualTo("Maxi");
    }

    @Test
    void noPermiteReservarDosVecesLaMismaButaca() {
        seats.save(new Seat("T2", "Test"));
        service.reserve("T2", "Maxi");

        assertThatThrownBy(() -> service.reserve("T2", "Ana"))
                .isInstanceOf(SeatAlreadyReservedException.class);
    }

    @Test
    void reservasConcurrentesSobreLaMismaButaca_soloUnaGana() throws Exception {
        seats.save(new Seat("T3", "Test"));

        ExecutorService pool = Executors.newFixedThreadPool(8);
        AtomicInteger ok = new AtomicInteger();
        AtomicInteger rechazos = new AtomicInteger();

        Future<?>[] futures = new Future<?>[8];
        for (int i = 0; i < 8; i++) {
            String cliente = "cli-" + i;
            futures[i] = pool.submit(() -> {
                try {
                    service.reserve("T3", cliente);
                    ok.incrementAndGet();
                } catch (RuntimeException e) {
                    rechazos.incrementAndGet();
                }
            });
        }
        for (Future<?> f : futures) {
            f.get();
        }
        pool.shutdown();

        // El bloqueo pesimista serializa: exactamente una reserva gana, el resto es rechazado.
        assertThat(ok.get()).isEqualTo(1);
        assertThat(rechazos.get()).isEqualTo(7);
        assertThat(seats.findById("T3").orElseThrow().isReserved()).isTrue();
    }
}
