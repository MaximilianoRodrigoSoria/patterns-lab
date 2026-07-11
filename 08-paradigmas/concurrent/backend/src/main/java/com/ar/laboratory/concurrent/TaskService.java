package com.ar.laboratory.concurrent;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

/**
 * Ejecuta N "tareas" (cada una simula ~200 ms de espera de I/O) de tres formas y mide el tiempo:
 * <b>secuencial</b>, <b>paralelo con virtual threads</b> (Java 21) y <b>paralelo con un pool
 * fijo</b> (platform threads). El contraste de tiempos ilustra concurrencia vs secuencial.
 *
 * <p>Incluye una demo de <b>race condition</b>: un contador incrementado por muchos hilos, sin y
 * con sincronización ({@link AtomicInteger}), para mostrar por qué el estado compartido mutable es
 * peligroso en concurrencia.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class TaskService {

    private static final long WORK_MILLIS = 200;

    /** Simula una tarea con espera de I/O y devuelve un resultado. */
    private int doWork(int i) {
        try {
            Thread.sleep(WORK_MILLIS);   // simula I/O (red / disco)
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return i * i;
    }

    /** Baseline: una tarea después de otra. Tiempo ~ N * WORK_MILLIS. */
    public long runSequential(int tasks) {
        long start = System.currentTimeMillis();
        int sum = 0;
        for (int i = 1; i <= tasks; i++) {
            sum += doWork(i);
        }
        return System.currentTimeMillis() - start;
    }

    /** Paralelo con virtual threads (Java 21): un hilo virtual por tarea, costo mínimo. */
    public long runVirtualThreads(int tasks) {
        long start = System.currentTimeMillis();
        try (ExecutorService exec = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<Integer>> futures = IntStream.rangeClosed(1, tasks)
                    .mapToObj(i -> CompletableFuture.supplyAsync(() -> doWork(i), exec))
                    .toList();
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        }
        return System.currentTimeMillis() - start;
    }

    /** Paralelo con un pool fijo de platform threads (acotado por el tamaño del pool). */
    public long runFixedPool(int tasks) {
        long start = System.currentTimeMillis();
        int poolSize = Math.min(tasks, Runtime.getRuntime().availableProcessors());
        ExecutorService exec = Executors.newFixedThreadPool(Math.max(1, poolSize));
        try {
            List<CompletableFuture<Integer>> futures = IntStream.rangeClosed(1, tasks)
                    .mapToObj(i -> CompletableFuture.supplyAsync(() -> doWork(i), exec))
                    .toList();
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        } finally {
            exec.shutdown();
        }
        return System.currentTimeMillis() - start;
    }

    /** Demo de race condition: incrementa un contador desde muchos hilos, sin y con protección. */
    public RaceResult raceDemo(int threads, int incrementsPerThread) {
        int[] unsafe = {0};                                  // estado compartido mutable (inseguro)
        AtomicInteger safe = new AtomicInteger(0);           // versión atómica (segura)
        try (ExecutorService exec = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<Void>> fs = IntStream.range(0, threads)
                    .mapToObj(t -> CompletableFuture.runAsync(() -> {
                        for (int i = 0; i < incrementsPerThread; i++) {
                            unsafe[0]++;                     // NO atómico: se pierden updates
                            safe.incrementAndGet();          // atómico: correcto
                        }
                    }, exec))
                    .toList();
            CompletableFuture.allOf(fs.toArray(new CompletableFuture[0])).join();
        }
        int expected = threads * incrementsPerThread;
        return new RaceResult(expected, unsafe[0], safe.get());
    }

    /** Resumen de tiempos para las tres estrategias y el speedup del paralelismo. */
    public record Timings(int tasks, long sequentialMs, long virtualThreadsMs, long fixedPoolMs,
                          String speedupVirtual) {}

    /** Resultado de la demo de race condition. */
    public record RaceResult(int expected, int unsafeCounter, int safeCounter) {}

    public Timings measure(int tasks) {
        long seq = runSequential(tasks);
        long vt = runVirtualThreads(tasks);
        long fp = runFixedPool(tasks);
        String speedup = vt > 0 ? String.format("%.1fx", (double) seq / vt) : "n/a";
        return new Timings(tasks, seq, vt, fp, speedup);
    }
}
