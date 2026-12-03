package com.empleared.dominio;

/**
 * Sector económico del mercado laboral. Es hijo directo de la plataforma.
 */
public class Sector extends ElementoJerarquia {

    public Sector(String id, String nombre, String descripcion) {
        super(id, nombre, TipoElemento.SECTOR, descripcion);
    }
}
