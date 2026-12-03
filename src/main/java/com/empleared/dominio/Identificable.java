package com.empleared.dominio;

/**
 * Contrato mínimo para los objetos que pueden identificarse dentro del sistema.
 * El identificador es la clave estable que usan el árbol y el grafo.
 */
public interface Identificable {

    String getId();

    String getNombre();
}
