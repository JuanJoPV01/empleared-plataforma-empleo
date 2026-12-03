package com.empleared.dominio;

import java.util.Objects;

/**
 * Clase base de las entidades del sistema.
 *
 * El identificador se normaliza a mayúsculas para que las búsquedas no dependan
 * de cómo lo escriba el usuario. La igualdad se define por el identificador:
 * un mismo objeto puede participar en el árbol y en el grafo sin duplicarse.
 */
public abstract class Elemento implements Identificable {

    private final String id;
    private String nombre;

    protected Elemento(String id, String nombre) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El identificador no puede estar vacío.");
        }
        this.id = normalizarId(id);
        setNombre(nombre);
    }

    private static String normalizarId(String id) {
        return id.trim().toUpperCase();
    }

    @Override
    public final String getId() {
        return id;
    }

    @Override
    public final String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public final boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Elemento elemento)) {
            return false;
        }
        return id.equals(elemento.id);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nombre + " (" + id + ")";
    }
}
