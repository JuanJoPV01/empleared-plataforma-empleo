package com.empleared.arbol;

import com.empleared.dominio.Identificable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Nodo de un árbol general.
 *
 * Cada nodo conoce su dato, su padre y la lista de sus hijos directos.
 * La referencia al padre permite resolver nivel, padre y ruta sin recorrer
 * todo el árbol.
 *
 * @param <T> tipo de dato almacenado; debe tener un identificador estable.
 */
public class NodoArbol<T extends Identificable> {

    private final T dato;
    private NodoArbol<T> padre;
    private final List<NodoArbol<T>> hijos;

    public NodoArbol(T dato) {
        this.dato = Objects.requireNonNull(dato, "El dato del nodo es obligatorio.");
        this.hijos = new ArrayList<>();
    }

    public T getDato() {
        return dato;
    }

    public NodoArbol<T> getPadre() {
        return padre;
    }

    public List<NodoArbol<T>> getHijos() {
        return Collections.unmodifiableList(hijos);
    }

    void agregarHijo(NodoArbol<T> hijo) {
        Objects.requireNonNull(hijo, "El hijo no puede ser nulo.");
        if (hijo == this) {
            throw new IllegalArgumentException("Un nodo no puede ser hijo de sí mismo.");
        }
        if (hijo.padre != null) {
            throw new IllegalStateException("El nodo ya tiene un padre asignado.");
        }
        hijo.padre = this;
        hijos.add(hijo);
    }

    void quitarHijo(NodoArbol<T> hijo) {
        if (hijos.remove(hijo)) {
            hijo.padre = null;
        }
    }

    public boolean esHoja() {
        return hijos.isEmpty();
    }

    public int getGrado() {
        return hijos.size();
    }

    @Override
    public String toString() {
        return dato.toString();
    }
}
