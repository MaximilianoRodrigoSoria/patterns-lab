package com.ar.laboratory.eventdriven;

/**
 * Evento de dominio: <b>hecho ocurrido</b> (un pedido fue creado). Es inmutable y describe algo que
 * ya pasó, en pasado ("placed"). El productor lo publica; los consumidores deciden qué hacer.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record OrderPlacedEvent(String orderId, String customer, int amountCents) {
}
