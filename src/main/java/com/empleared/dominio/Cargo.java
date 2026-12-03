package com.empleared.dominio;

/**
 * Cargo o rol profesional dentro de un área. Es hijo de un Área y agrupa
 * las vacantes publicadas para ese rol.
 */
public class Cargo extends ElementoJerarquia {

    public Cargo(String id, String nombre, String descripcion) {
        super(id, nombre, TipoElemento.CARGO, descripcion);
    }
}
