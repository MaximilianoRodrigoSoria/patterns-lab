package com.ar.laboratory.aopmetrics.shared;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Acumulador thread-safe de metricas de un metodo: cantidad de invocaciones, tiempo total,
 * y maximo observado. Deriva el promedio bajo demanda.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class MethodStat {

    private final AtomicLong count = new AtomicLong();
    private final AtomicLong totalMillis = new AtomicLong();
    private final AtomicLong maxMillis = new AtomicLong();

    public void record(long millis) {
        count.incrementAndGet();
        totalMillis.addAndGet(millis);
        maxMillis.accumulateAndGet(millis, Math::max);
    }

    public long getCount() {
        return count.get();
    }

    public long getTotalMillis() {
        return totalMillis.get();
    }

    public long getMaxMillis() {
        return maxMillis.get();
    }

    public double getAvgMillis() {
        long c = count.get();
        return c == 0 ? 0.0 : (double) totalMillis.get() / c;
    }
}
