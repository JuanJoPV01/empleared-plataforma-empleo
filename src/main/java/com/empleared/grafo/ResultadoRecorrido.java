package com.empleared.grafo;

import com.empleared.dominio.Vertice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Resultado de un recorrido BFS o DFS.
 *
 * Guarda el orden de visita, el nivel/profundidad de cada vértice, el padre
 * que lo descubrió y la arista usada. Con esos datos se puede reconstruir un
 * camino sin volver a recorrer el grafo.
 */
public class ResultadoRecorrido {

    private final String algoritmo;
    private final Vertice origen;
    private final List<Vertice> orden;
    private final Map<String, Integer> niveles;
    private final Map<String, String> padres;
    private final Map<String, Arista> aristasPadre;
    private final Map<String, Vertice> verticesPorId;

    public ResultadoRecorrido(String algoritmo,
                              Vertice origen,
                              List<Vertice> orden,
                              Map<String, Integer> niveles,
                              Map<String, String> padres,
                              Map<String, Arista> aristasPadre,
                              Map<String, Vertice> verticesPorId) {
        this.algoritmo = algoritmo;
        this.origen = origen;
        this.orden = new ArrayList<>(orden);
        this.niveles = new LinkedHashMap<>(niveles);
        this.padres = new LinkedHashMap<>(padres);
        this.aristasPadre = new LinkedHashMap<>(aristasPadre);
        this.verticesPorId = new LinkedHashMap<>(verticesPorId);
    }

    public String getAlgoritmo() {
        return algoritmo;
    }

    public Vertice getOrigen() {
        return origen;
    }

    public List<Vertice> getOrden() {
        return Collections.unmodifiableList(orden);
    }

    public int getNivel(String idVertice) {
        return niveles.getOrDefault(idVertice.toUpperCase(), -1);
    }

    public boolean alcanzado(String idVertice) {
        return niveles.containsKey(idVertice.toUpperCase());
    }

    public String getPadre(String idVertice) {
        return padres.get(idVertice.toUpperCase());
    }

    /**
     * Camino desde el origen hasta el destino usando los padres del
     * recorrido. En BFS es un camino con el mínimo número de aristas; en DFS
     * es el camino del árbol de descubrimiento y no necesariamente el más
     * corto.
     */
    public List<Vertice> caminoA(String idDestino) {
        String destino = idDestino.trim().toUpperCase();
        if (!niveles.containsKey(destino)) {
            return Collections.emptyList();
        }
        List<Vertice> camino = new ArrayList<>();
        String actual = destino;
        while (actual != null) {
            camino.add(verticesPorId.get(actual));
            actual = padres.get(actual);
        }
        Collections.reverse(camino);
        return camino;
    }

    public List<Arista> aristasCaminoA(String idDestino) {
        String destino = idDestino.trim().toUpperCase();
        if (!niveles.containsKey(destino)) {
            return Collections.emptyList();
        }
        List<Arista> aristas = new ArrayList<>();
        String actual = destino;
        while (padres.get(actual) != null) {
            aristas.add(aristasPadre.get(actual));
            actual = padres.get(actual);
        }
        Collections.reverse(aristas);
        return aristas;
    }

    public int getCantidadVisitados() {
        return orden.size();
    }
}
