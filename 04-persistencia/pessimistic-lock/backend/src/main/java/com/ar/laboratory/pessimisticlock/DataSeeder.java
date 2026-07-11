package com.ar.laboratory.pessimisticlock;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Precarga butacas de ejemplo para que los curl del README funcionen ni bien levanta.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final SeatRepository seats;

    public DataSeeder(SeatRepository seats) {
        this.seats = seats;
    }

    @Override
    public void run(String... args) {
        seats.save(new Seat("A1", "Platea"));
        seats.save(new Seat("A2", "Platea"));
        seats.save(new Seat("B1", "Pullman"));
    }
}
