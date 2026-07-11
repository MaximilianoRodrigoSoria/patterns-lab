package com.ar.laboratory.clean.adapters.web;

/**
 * View model: el dato ya formateado para la vista (precio como etiqueta). Es lo que produce
 * el presenter y devuelve el controller. La presentación vive en la capa de adaptadores.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record ProductViewModel(String id, String name, String priceLabel) {
}
