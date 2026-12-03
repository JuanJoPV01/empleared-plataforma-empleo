package com.empleared.grafo;

import com.empleared.dominio.Vertice;

import java.util.Objects;

/**
 * Arista vista desde el vértice destino. Se usa para mostrar las conexiones
 * entrantes, algo indispensable en un grafo dirigido.
 */
public class ConexionEntrante {

    private final Vertice origen;
    private final Arista arista;

    public ConexionEntrante(Vertice origen, Arista arista) {
        this.origen = Objects.requireNonNull(origen);
        this.arista = Objects.requireNonNull(arista);
    }

    public Vertice getOrigen() {
        return origen;
    }

    public Arista getArista() {
        return arista;
    }

    @Override
    public String toString() {
        return "<- " + origen.getNombre() + " (" + origen.getId() + ") ["
                + arista.getDescripcion() + "]";
    }
}
