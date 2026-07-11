package com.ar.laboratory.bulkhead;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que, al superar la concurrencia permitida, las llamadas extra son rechazadas por el
 * bulkhead (fallback) en vez de consumir más hilos.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest
class BulkheadTest {

    @Autowired
    private WorkService service;

    @Test
    void rechazaLasLlamadasQueSuperanLaConcurrenciaPermitida() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(6);
        List<Future<String>> futures = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            futures.add(pool.submit(service::work));
        }

        long full = 0;
        for (Future<String> f : futures) {
            if (f.get().startsWith("BULKHEAD_FULL")) {
                full++;
            }
        }
        pool.shutdown();

        // con máx 2 concurrentes y 6 disparadas juntas, varias deben ser rechazadas
        assertThat(full).isGreaterThan(0);
    }
}
