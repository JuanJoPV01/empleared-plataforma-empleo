package com.empleared.dominio;

/**
 * Tipos de nodo que puede contener el catálogo jerárquico de EmpleaRed.
 */
public enum TipoElemento {

    PLATAFORMA("Plataforma"),
    SECTOR("Sector"),
    AREA("Área"),
    CARGO("Cargo"),
    VACANTE("Vacante");

    private final String etiqueta;

    TipoElemento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
