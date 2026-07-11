package com.ar.laboratory.aopmetrics.example;

import com.ar.laboratory.aopmetrics.shared.Timed;
import org.springframework.stereotype.Service;

/**
 * Operaciones de costo variable para que las metricas tengan algo interesante que medir.
 * NO cronometra nada por su cuenta: la anotacion {@link Timed} + el aspecto lo hacen.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class MathService {

    /** Fibonacci recursivo ingenuo: crece rapido, buen candidato para ver la duracion. */
    @Timed("fibonacci")
    public long fibonacci(int n) {
        return fib(n);
    }

    private long fib(int n) {
        return n < 2 ? n : fib(n - 1) + fib(n - 2);
    }

    /** Test de primalidad por division tentativa. */
    @Timed("isPrime")
    public boolean isPrime(long n) {
        if (n < 2) {
            return false;
        }
        for (long i = 2; i * i <= n; i++) {
            if (n % i == 0) {
                return false;
            }
        }
        return true;
    }
}
