package com.empleared.grafo;

import com.empleared.dominio.TipoRelacion;
import com.empleared.dominio.Vertice;

import java.util.Objects;

/**
 * Arista dirigida de la red.
 *
 * El destino y el tipo de relación definen la conexión. El nivel solo se usa
 * en relaciones académicas/laborales (domina y habilita); para postulaciones
 * y recomendaciones vale 0. Los recorridos BFS y DFS no usan el nivel como
 * peso: la red se recorrió como un grafo no ponderado.
 */
public class Arista {

    private final Vertice destino;
    private final TipoRelacion tipo;
    private final int nivel;

    public Arista(Vertice destino, TipoRelacion tipo, int nivel) {
        this.destino = Objects.requireNonNull(destino, "El destino es obligatorio.");
        this.tipo = Objects.requireNonNull(tipo, "El tipo de relación es obligatorio.");
        if (nivel < 0 || nivel > 5) {
            throw new IllegalArgumentException("El nivel debe estar entre 0 y 5.");
        }
        if ((tipo == TipoRelacion.DOMINA || tipo == TipoRelacion.HABILITA)
                && nivel == 0) {
            throw new IllegalArgumentException(
                    "Las relaciones " + tipo.getEtiqueta() + " requieren un nivel entre 1 y 5.");
        }
        this.nivel = nivel;
    }

    public Vertice getDestino() {
        return destino;
    }

    public TipoRelacion getTipo() {
        return tipo;
    }

    public int getNivel() {
        return nivel;
    }

    public String getDescripcion() {
        if (nivel > 0) {
            return tipo.getEtiqueta() + " (nivel " + nivel + ")";
        }
        return tipo.getEtiqueta();
    }

    @Override
    public String toString() {
        return "-> " + destino.getNombre() + " (" + destino.getId() + ") ["
                + getDescripcion() + "]";
    }
}
