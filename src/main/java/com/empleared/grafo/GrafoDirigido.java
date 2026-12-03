package com.empleared.grafo;

import com.empleared.dominio.TipoRelacion;
import com.empleared.dominio.TipoVertice;
import com.empleared.dominio.Vertice;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Grafo dirigido implementado con lista de adyacencia.
 *
 * Se eligió una lista de adyacencia porque la red es dispersa: cada candidato
 * domina pocas competencias, cada vacante exige pocas competencias y no todos
 * los pares de vértices están conectados. Una matriz de adyacencia gastaría
 * memoria en ceros.
 *
 * No se usa ninguna librería de grafos: las operaciones, BFS, DFS, detección
 * de ciclos y reconstrucción de caminos están implementadas en esta clase.
 */
public class GrafoDirigido {

    private final Map<Vertice, List<Arista>> adyacencias;
    private final Map<String, Vertice> verticesPorId;

    public GrafoDirigido() {
        this.adyacencias = new LinkedHashMap<>();
        this.verticesPorId = new LinkedHashMap<>();
    }

    private String clave(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El identificador no puede estar vacío.");
        }
        return id.trim().toUpperCase();
    }

    public void agregarVertice(Vertice vertice) {
        if (vertice == null) {
            throw new IllegalArgumentException("El vértice no puede ser nulo.");
        }
        String id = clave(vertice.getId());
        if (verticesPorId.containsKey(id)) {
            throw new IllegalArgumentException(
                    "Ya existe un vértice con identificador " + id + ".");
        }
        verticesPorId.put(id, vertice);
        adyacencias.put(vertice, new ArrayList<>());
    }

    public Vertice buscarVertice(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        return verticesPorId.get(clave(id));
    }

    public Vertice exigirVertice(String id) {
        Vertice vertice = buscarVertice(id);
        if (vertice == null) {
            throw new IllegalArgumentException(
                    "No existe un vértice con identificador " + id + ".");
        }
        return vertice;
    }

    public boolean existeVertice(String id) {
        return buscarVertice(id) != null;
    }

    public List<Vertice> getVertices() {
        return Collections.unmodifiableList(new ArrayList<>(verticesPorId.values()));
    }

    public int getCantidadVertices() {
        return verticesPorId.size();
    }

    public int getCantidadAristas() {
        int total = 0;
        for (List<Arista> lista : adyacencias.values()) {
            total += lista.size();
        }
        return total;
    }

    /**
     * Agrega una conexión dirigida. Se impide duplicar exactamente la misma
     * relación entre el mismo origen y destino.
     */
    public Arista agregarArista(String idOrigen,
                                String idDestino,
                                TipoRelacion tipo,
                                int nivel) {
        Vertice origen = exigirVertice(idOrigen);
        Vertice destino = exigirVertice(idDestino);
        if (origen.equals(destino)) {
            throw new IllegalArgumentException("No se permiten bucles sobre el mismo vértice.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de relación es obligatorio.");
        }
        List<Arista> salientes = adyacencias.get(origen);
        for (Arista existente : salientes) {
            if (existente.getDestino().equals(destino)
                    && existente.getTipo() == tipo) {
                throw new IllegalArgumentException(
                        "La conexión ya existe: " + origen.getId() + " -> "
                                + destino.getId() + " (" + tipo.getEtiqueta() + ").");
            }
        }
        Arista nueva = new Arista(destino, tipo, nivel);
        salientes.add(nueva);
        return nueva;
    }

    public List<Arista> aristasSalida(String idVertice) {
        Vertice vertice = exigirVertice(idVertice);
        return Collections.unmodifiableList(adyacencias.get(vertice));
    }

    public List<Vertice> vecinosSalida(String idVertice) {
        List<Vertice> vecinos = new ArrayList<>();
        for (Arista arista : aristasSalida(idVertice)) {
            vecinos.add(arista.getDestino());
        }
        return vecinos;
    }

    public List<ConexionEntrante> aristasEntrada(String idVertice) {
        Vertice destino = exigirVertice(idVertice);
        List<ConexionEntrante> entrantes = new ArrayList<>();
        for (Map.Entry<Vertice, List<Arista>> entrada : adyacencias.entrySet()) {
            for (Arista arista : entrada.getValue()) {
                if (arista.getDestino().equals(destino)) {
                    entrantes.add(new ConexionEntrante(entrada.getKey(), arista));
                }
            }
        }
        return entrantes;
    }

    public boolean conexionDirecta(String idOrigen, String idDestino) {
        Vertice origen = exigirVertice(idOrigen);
        Vertice destino = exigirVertice(idDestino);
        for (Arista arista : adyacencias.get(origen)) {
            if (arista.getDestino().equals(destino)) {
                return true;
            }
        }
        return false;
    }

    public int gradoSalida(String idVertice) {
        return aristasSalida(idVertice).size();
    }

    public int gradoEntrada(String idVertice) {
        return aristasEntrada(idVertice).size();
    }

    public int gradoTotal(String idVertice) {
        return gradoSalida(idVertice) + gradoEntrada(idVertice);
    }

    /**
     * Elimina el vértice y todas las conexiones que dependen de él:
     * las salientes y las entrantes. Devuelve la cantidad de aristas
     * eliminadas para que la operación sea verificable.
     */
    public int eliminarVertice(String idVertice) {
        Vertice vertice = exigirVertice(idVertice);
        int eliminadas = adyacencias.get(vertice).size();
        for (List<Arista> lista : adyacencias.values()) {
            int antes = lista.size();
            lista.removeIf(arista -> arista.getDestino().equals(vertice));
            eliminadas += antes - lista.size();
        }
        adyacencias.remove(vertice);
        verticesPorId.remove(clave(vertice.getId()));
        return eliminadas;
    }

    /**
     * Elimina todas las conexiones directas entre origen y destino.
     */
    public int eliminarArista(String idOrigen, String idDestino) {
        Vertice origen = exigirVertice(idOrigen);
        Vertice destino = exigirVertice(idDestino);
        List<Arista> salientes = adyacencias.get(origen);
        int antes = salientes.size();
        salientes.removeIf(arista -> arista.getDestino().equals(destino));
        return antes - salientes.size();
    }

    /**
     * Recorrido BFS: usa una cola y explora por niveles de distancia.
     * El mapa de padres permite reconstruir el camino más corto en aristas.
     */
    public ResultadoRecorrido bfs(String idInicio) {
        Vertice inicio = exigirVertice(idInicio);
        List<Vertice> orden = new ArrayList<>();
        Map<String, Integer> niveles = new LinkedHashMap<>();
        Map<String, String> padres = new LinkedHashMap<>();
        Map<String, Arista> aristasPadre = new LinkedHashMap<>();
        Map<String, Vertice> vertices = new LinkedHashMap<>();
        Deque<Vertice> cola = new ArrayDeque<>();

        String idRaiz = clave(inicio.getId());
        niveles.put(idRaiz, 0);
        padres.put(idRaiz, null);
        vertices.put(idRaiz, inicio);
        cola.addLast(inicio);

        while (!cola.isEmpty()) {
            Vertice actual = cola.removeFirst();
            orden.add(actual);
            int nivelActual = niveles.get(clave(actual.getId()));
            for (Arista arista : adyacencias.get(actual)) {
                Vertice destino = arista.getDestino();
                String idDestino = clave(destino.getId());
                if (!niveles.containsKey(idDestino)) {
                    niveles.put(idDestino, nivelActual + 1);
                    padres.put(idDestino, clave(actual.getId()));
                    aristasPadre.put(idDestino, arista);
                    vertices.put(idDestino, destino);
                    cola.addLast(destino);
                }
            }
        }
        return new ResultadoRecorrido("BFS", inicio, orden, niveles,
                padres, aristasPadre, vertices);
    }

    /**
     * Recorrido DFS recursivo: explora una rama hasta el fondo antes de
     * retroceder. El nivel guardado es la profundidad de descubrimiento.
     */
    public ResultadoRecorrido dfs(String idInicio) {
        Vertice inicio = exigirVertice(idInicio);
        List<Vertice> orden = new ArrayList<>();
        Map<String, Integer> niveles = new LinkedHashMap<>();
        Map<String, String> padres = new LinkedHashMap<>();
        Map<String, Arista> aristasPadre = new LinkedHashMap<>();
        Map<String, Vertice> vertices = new LinkedHashMap<>();
        Set<String> visitados = new LinkedHashSet<>();

        String idRaiz = clave(inicio.getId());
        padres.put(idRaiz, null);
        vertices.put(idRaiz, inicio);
        dfsRecursivo(inicio, 0, visitados, orden, niveles, padres,
                aristasPadre, vertices);

        return new ResultadoRecorrido("DFS", inicio, orden, niveles,
                padres, aristasPadre, vertices);
    }

    private void dfsRecursivo(Vertice actual,
                              int profundidad,
                              Set<String> visitados,
                              List<Vertice> orden,
                              Map<String, Integer> niveles,
                              Map<String, String> padres,
                              Map<String, Arista> aristasPadre,
                              Map<String, Vertice> vertices) {
        String idActual = clave(actual.getId());
        visitados.add(idActual);
        niveles.put(idActual, profundidad);
        orden.add(actual);
        vertices.put(idActual, actual);

        for (Arista arista : adyacencias.get(actual)) {
            Vertice destino = arista.getDestino();
            String idDestino = clave(destino.getId());
            if (!visitados.contains(idDestino)) {
                padres.put(idDestino, idActual);
                aristasPadre.put(idDestino, arista);
                dfsRecursivo(destino, profundidad + 1, visitados, orden,
                        niveles, padres, aristasPadre, vertices);
            }
        }
    }

    /**
     * Detecta ciclos formados exclusivamente por relaciones de recomendación.
     *
     * No se ejecuta sobre todo el grafo porque las relaciones competencia ->
     * vacante y vacante -> competencia forman ciclos estructurales que no son
     * un error del negocio. El ciclo relevante es el de recomendaciones entre
     * candidatos.
     */
    public List<List<Vertice>> detectarCiclosRecomendacion() {
        Map<String, Integer> color = new LinkedHashMap<>();
        Deque<Vertice> pila = new ArrayDeque<>();
        Map<String, Integer> posicion = new LinkedHashMap<>();
        List<List<Vertice>> ciclos = new ArrayList<>();
        Set<String> claves = new HashSet<>();

        for (Vertice vertice : verticesPorId.values()) {
            if (color.getOrDefault(clave(vertice.getId()), 0) == 0) {
                buscarCiclos(vertice, color, pila, posicion, ciclos, claves);
            }
        }
        return ciclos;
    }

    private void buscarCiclos(Vertice actual,
                              Map<String, Integer> color,
                              Deque<Vertice> pila,
                              Map<String, Integer> posicion,
                              List<List<Vertice>> ciclos,
                              Set<String> claves) {
        String idActual = clave(actual.getId());
        color.put(idActual, 1);
        posicion.put(idActual, pila.size());
        pila.addLast(actual);

        for (Arista arista : adyacencias.get(actual)) {
            if (arista.getTipo() != TipoRelacion.RECOMIENDA) {
                continue;
            }
            Vertice destino = arista.getDestino();
            String idDestino = clave(destino.getId());
            int estado = color.getOrDefault(idDestino, 0);
            if (estado == 0) {
                buscarCiclos(destino, color, pila, posicion, ciclos, claves);
            } else if (estado == 1) {
                int inicio = posicion.get(idDestino);
                List<Vertice> ciclo = new ArrayList<>();
                int indice = 0;
                for (Vertice vertice : pila) {
                    if (indice >= inicio) {
                        ciclo.add(vertice);
                    }
                    indice++;
                }
                ciclo.add(destino);
                String clave = claveCiclo(ciclo);
                if (claves.add(clave)) {
                    ciclos.add(ciclo);
                }
            }
        }

        pila.removeLast();
        posicion.remove(idActual);
        color.put(idActual, 2);
    }

    private String claveCiclo(List<Vertice> ciclo) {
        int n = ciclo.size() - 1;
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            ids.add(ciclo.get(i).getId());
        }
        int minimo = 0;
        for (int i = 1; i < ids.size(); i++) {
            if (ids.get(i).compareTo(ids.get(minimo)) < 0) {
                minimo = i;
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(ids.get((minimo + i) % n)).append("->");
        }
        sb.append(ids.get(minimo));
        return sb.toString();
    }

    public Map<TipoVertice, Integer> contarVerticesPorTipo() {
        Map<TipoVertice, Integer> conteo = new LinkedHashMap<>();
        for (TipoVertice tipo : TipoVertice.values()) {
            conteo.put(tipo, 0);
        }
        for (Vertice vertice : verticesPorId.values()) {
            conteo.merge(vertice.getTipoVertice(), 1, Integer::sum);
        }
        return conteo;
    }

    public Map<TipoRelacion, Integer> contarAristasPorTipo() {
        Map<TipoRelacion, Integer> conteo = new LinkedHashMap<>();
        for (TipoRelacion tipo : TipoRelacion.values()) {
            conteo.put(tipo, 0);
        }
        for (List<Arista> lista : adyacencias.values()) {
            for (Arista arista : lista) {
                conteo.merge(arista.getTipo(), 1, Integer::sum);
            }
        }
        return conteo;
    }

    /**
     * Vista textual de todas las listas de adyacencia. Muestra grados y
     * conexiones salientes; las entrantes se consultan aparte.
     */
    public String representacionAdyacencia() {
        StringBuilder sb = new StringBuilder();
        for (Vertice vertice : verticesPorId.values()) {
            String id = vertice.getId();
            sb.append(vertice.getNombre())
                    .append(" (").append(id).append(") [")
                    .append(vertice.getTipoVertice().getEtiqueta()).append("]")
                    .append(" | salida=").append(gradoSalida(id))
                    .append(", entrada=").append(gradoEntrada(id))
                    .append(", total=").append(gradoTotal(id))
                    .append(System.lineSeparator());
            List<Arista> salientes = adyacencias.get(vertice);
            if (salientes.isEmpty()) {
                sb.append("    (sin conexiones salientes)")
                        .append(System.lineSeparator());
            } else {
                for (Arista arista : salientes) {
                    sb.append("    ").append(arista)
                            .append(System.lineSeparator());
                }
            }
        }
        return sb.toString();
    }
}
