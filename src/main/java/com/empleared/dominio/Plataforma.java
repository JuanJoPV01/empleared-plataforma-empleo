package com.empleared.dominio;

/**
 * Nodo raíz del catálogo. Representa la plataforma EmpleaRed como contenedor
 * de todos los sectores laborales.
 */
public class Plataforma extends ElementoJerarquia {

    public Plataforma(String id, String nombre, String descripcion) {
        super(id, nombre, TipoElemento.PLATAFORMA, descripcion);
    }
}
