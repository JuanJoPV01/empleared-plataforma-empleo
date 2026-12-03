package com.empleared.dominio;

/**
 * Área de especialización dentro de un sector. Es hija de un Sector.
 */
public class Area extends ElementoJerarquia {

    public Area(String id, String nombre, String descripcion) {
        super(id, nombre, TipoElemento.AREA, descripcion);
    }
}
