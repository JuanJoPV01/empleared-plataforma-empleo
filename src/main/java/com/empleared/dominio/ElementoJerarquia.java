package com.empleared.dominio;

import java.util.Objects;

/**
 * Elemento que puede formar parte del catálogo jerárquico.
 *
 * Sector, Área, Cargo y Vacante comparten identificación, nombre y descripción.
 * Vacante, además, implementa Vertice para participar en la red.
 */
public abstract class ElementoJerarquia extends Elemento {

    private final TipoElemento tipo;
    private String descripcion;

    protected ElementoJerarquia(String id, String nombre, TipoElemento tipo, String descripcion) {
        super(id, nombre);
        this.tipo = Objects.requireNonNull(tipo, "El tipo de elemento es obligatorio.");
        setDescripcion(descripcion);
    }

    public final TipoElemento getTipo() {
        return tipo;
    }

    public final String getDescripcion() {
        return descripcion;
    }

    public final void setDescripcion(String descripcion) {
        this.descripcion = descripcion == null ? "" : descripcion.trim();
    }

    @Override
    public String toString() {
        return "[" + tipo.getEtiqueta().toUpperCase() + "] "
                + getNombre() + " (" + getId() + ")";
    }
}
