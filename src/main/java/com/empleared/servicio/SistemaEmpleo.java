package com.empleared.servicio;

import com.empleared.arbol.ArbolGeneral;
import com.empleared.arbol.NodoArbol;
import com.empleared.dominio.Area;
import com.empleared.dominio.Candidato;
import com.empleared.dominio.Cargo;
import com.empleared.dominio.Competencia;
import com.empleared.dominio.ElementoJerarquia;
import com.empleared.dominio.Plataforma;
import com.empleared.dominio.Sector;
import com.empleared.dominio.TipoElemento;
import com.empleared.dominio.TipoRelacion;
import com.empleared.dominio.TipoVertice;
import com.empleared.dominio.Vacante;
import com.empleared.dominio.Vertice;
import com.empleared.grafo.Arista;
import com.empleared.grafo.ConexionEntrante;
import com.empleared.grafo.GrafoDirigido;
import com.empleared.grafo.ResultadoRecorrido;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Lógica funcional que integra el catálogo jerárquico y la red de talento.
 *
 * Esta clase es la única que conoce ambos componentes a la vez. El árbol y el
 * grafo siguen siendo estructuras independientes, pero comparten las mismas
 * vacantes: una vacante insertada en el árbol se registra automáticamente
 * como vértice de la red, y al eliminar un subárbol se retiran del grafo las
 * vacantes que queden sin catálogo.
 */
public class SistemaEmpleo {

    public static final String ID_RAIZ = "PLA-001";
    public static final String NOMBRE_RAIZ = "Catálogo EmpleaRed";

    private final ArbolGeneral<ElementoJerarquia> catalogo;
    private final GrafoDirigido red;

    public SistemaEmpleo() {
        this.catalogo = new ArbolGeneral<>();
        this.red = new GrafoDirigido();
    }

    public ArbolGeneral<ElementoJerarquia> getCatalogo() {
        return catalogo;
    }

    public GrafoDirigido getRed() {
        return red;
    }

    public String getRaizId() {
        return ID_RAIZ;
    }

    /**
     * Crea la raíz del catálogo. Solo se llama una vez, al cargar el sistema.
     */
    public void inicializarCatalogo() {
        if (!catalogo.esVacio()) {
            throw new IllegalStateException("El catálogo ya fue inicializado.");
        }
        catalogo.insertarRaiz(new Plataforma(ID_RAIZ, NOMBRE_RAIZ,
                "Plataforma que organiza sectores, áreas, cargos y vacantes."));
    }

    /**
     * Inserta un elemento en la jerarquía y valida que el tipo de hijo
     * corresponda al tipo de padre. Una vacante también se agrega a la red.
     */
    public ElementoJerarquia agregarElemento(String idPadre,
                                             ElementoJerarquia elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("El elemento es obligatorio.");
        }
        NodoArbol<ElementoJerarquia> padre = catalogo.buscar(idPadre);
        if (padre == null) {
            throw new IllegalArgumentException(
                    "No existe el padre " + idPadre + " en el catálogo.");
        }
        validarRelacionJerarquica(padre.getDato().getTipo(), elemento.getTipo());

        if (elemento instanceof Vacante vacante && red.existeVertice(vacante.getId())) {
            throw new IllegalArgumentException(
                    "La vacante ya existe en la red: " + vacante.getId() + ".");
        }

        catalogo.insertar(idPadre, elemento);

        if (elemento instanceof Vacante vacante) {
            try {
                red.agregarVertice(vacante);
            } catch (RuntimeException ex) {
                catalogo.eliminar(vacante.getId());
                throw ex;
            }
        }
        return elemento;
    }

    private void validarRelacionJerarquica(TipoElemento padre, TipoElemento hijo) {
        boolean valida = switch (hijo) {
            case SECTOR -> padre == TipoElemento.PLATAFORMA;
            case AREA -> padre == TipoElemento.SECTOR;
            case CARGO -> padre == TipoElemento.AREA;
            case VACANTE -> padre == TipoElemento.CARGO;
            case PLATAFORMA -> false;
        };
        if (!valida) {
            throw new IllegalArgumentException(
                    "Un " + hijo.getEtiqueta().toLowerCase()
                            + " no puede ser hijo de un "
                            + padre.getEtiqueta().toLowerCase() + ".");
        }
    }

    public Sector registrarSector(String idPadre, String id, String nombre,
                                  String descripcion) {
        Sector sector = new Sector(id, nombre, descripcion);
        agregarElemento(idPadre, sector);
        return sector;
    }

    public Area registrarArea(String idPadre, String id, String nombre,
                              String descripcion) {
        Area area = new Area(id, nombre, descripcion);
        agregarElemento(idPadre, area);
        return area;
    }

    public Cargo registrarCargo(String idPadre, String id, String nombre,
                                String descripcion) {
        Cargo cargo = new Cargo(id, nombre, descripcion);
        agregarElemento(idPadre, cargo);
        return cargo;
    }

    public Vacante registrarVacante(String idPadre,
                                    String id,
                                    String nombre,
                                    String descripcion,
                                    double salario,
                                    String modalidad,
                                    int experienciaAnios) {
        Vacante vacante = new Vacante(id, nombre, descripcion, salario,
                modalidad, experienciaAnios);
        agregarElemento(idPadre, vacante);
        return vacante;
    }

    public void agregarCandidato(Candidato candidato) {
        if (candidato == null) {
            throw new IllegalArgumentException("El candidato es obligatorio.");
        }
        validarIdLibreEnRed(candidato.getId());
        red.agregarVertice(candidato);
    }

    public Candidato registrarCandidato(String id,
                                        String nombre,
                                        String email,
                                        String ciudad,
                                        int experienciaAnios) {
        Candidato candidato = new Candidato(id, nombre, email, ciudad,
                experienciaAnios);
        agregarCandidato(candidato);
        return candidato;
    }

    public void agregarCompetencia(Competencia competencia) {
        if (competencia == null) {
            throw new IllegalArgumentException("La competencia es obligatoria.");
        }
        validarIdLibreEnRed(competencia.getId());
        red.agregarVertice(competencia);
    }

    public Competencia registrarCompetencia(String id, String nombre,
                                            String areaConocimiento) {
        Competencia competencia = new Competencia(id, nombre, areaConocimiento);
        agregarCompetencia(competencia);
        return competencia;
    }

    private void validarIdLibreEnRed(String id) {
        if (red.existeVertice(id)) {
            throw new IllegalArgumentException(
                    "Ya existe un vértice con identificador " + id + ".");
        }
        if (catalogo.existe(id)) {
            throw new IllegalArgumentException(
                    "El identificador " + id + " ya pertenece al catálogo.");
        }
    }

    public ElementoJerarquia buscarElemento(String id) {
        NodoArbol<ElementoJerarquia> nodo = catalogo.buscar(id);
        return nodo == null ? null : nodo.getDato();
    }

    public NodoArbol<ElementoJerarquia> buscarNodo(String id) {
        return catalogo.buscar(id);
    }

    /**
     * Modifica nombre y descripción sin reemplazar el nodo; las relaciones
     * padre-hijo y la participación en el grafo se conservan.
     */
    public ElementoJerarquia modificarElemento(String id,
                                               String nuevoNombre,
                                               String nuevaDescripcion) {
        NodoArbol<ElementoJerarquia> nodo = catalogo.buscar(id);
        if (nodo == null) {
            throw new IllegalArgumentException(
                    "No existe un elemento con identificador " + id + ".");
        }
        ElementoJerarquia elemento = nodo.getDato();
        elemento.setNombre(nuevoNombre);
        elemento.setDescripcion(nuevaDescripcion);
        return elemento;
    }

    public Vacante modificarVacante(String id,
                                    String nuevoNombre,
                                    String nuevaDescripcion,
                                    double nuevoSalario,
                                    String nuevaModalidad,
                                    int nuevaExperiencia) {
        NodoArbol<ElementoJerarquia> nodo = catalogo.buscar(id);
        if (nodo == null || !(nodo.getDato() instanceof Vacante vacante)) {
            throw new IllegalArgumentException(
                    "No existe una vacante con identificador " + id + ".");
        }
        vacante.setNombre(nuevoNombre);
        vacante.setDescripcion(nuevaDescripcion);
        vacante.setSalario(nuevoSalario);
        vacante.setModalidad(nuevaModalidad);
        vacante.setExperienciaAnios(nuevaExperiencia);
        return vacante;
    }

    /**
     * Elimina un nodo y su subárbol. Antes de borrar la jerarquía, retira de
     * la red las vacantes contenidas en el subárbol y todas sus conexiones.
     */
    public ResultadoEliminacion eliminarElemento(String id) {
        NodoArbol<ElementoJerarquia> nodo = catalogo.buscar(id);
        if (nodo == null) {
            throw new IllegalArgumentException(
                    "No existe un elemento con identificador " + id + ".");
        }
        if (nodo == catalogo.getRaiz()) {
            throw new IllegalArgumentException(
                    "No se puede eliminar la raíz del catálogo.");
        }

        List<ElementoJerarquia> subarbol = catalogo.subarbol(id);
        List<Vacante> vacantes = new ArrayList<>();
        int aristasRetiradas = 0;
        for (ElementoJerarquia elemento : subarbol) {
            if (elemento instanceof Vacante vacante
                    && red.existeVertice(vacante.getId())) {
                aristasRetiradas += red.eliminarVertice(vacante.getId());
                vacantes.add(vacante);
            }
        }
        List<ElementoJerarquia> eliminados = catalogo.eliminar(id);
        return new ResultadoEliminacion(eliminados, vacantes, aristasRetiradas);
    }

    /**
     * Crea una conexión validando el tipo de los extremos y el nivel.
     * Esto evita relaciones incoherentes, por ejemplo una vacante que
     * "recomienda" a un candidato.
     */
    public Arista crearConexion(String idOrigen,
                                String idDestino,
                                TipoRelacion tipo,
                                int nivel) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de relación es obligatorio.");
        }
        Vertice origen = red.exigirVertice(idOrigen);
        Vertice destino = red.exigirVertice(idDestino);

        switch (tipo) {
            case DOMINA -> {
                exigirTipo(origen, TipoVertice.CANDIDATO, tipo);
                exigirTipo(destino, TipoVertice.COMPETENCIA, tipo);
                exigirNivel(nivel, tipo);
            }
            case HABILITA -> {
                exigirTipo(origen, TipoVertice.COMPETENCIA, tipo);
                exigirTipo(destino, TipoVertice.VACANTE, tipo);
                exigirNivel(nivel, tipo);
            }
            case POSTULA -> {
                exigirTipo(origen, TipoVertice.CANDIDATO, tipo);
                exigirTipo(destino, TipoVertice.VACANTE, tipo);
                nivel = 0;
            }
            case RECOMIENDA -> {
                exigirTipo(origen, TipoVertice.CANDIDATO, tipo);
                exigirTipo(destino, TipoVertice.CANDIDATO, tipo);
                nivel = 0;
            }
        }
        return red.agregarArista(idOrigen, idDestino, tipo, nivel);
    }

    private void exigirTipo(Vertice vertice, TipoVertice esperado,
                            TipoRelacion relacion) {
        if (vertice.getTipoVertice() != esperado) {
            throw new IllegalArgumentException(
                    "La relación " + relacion.getEtiqueta() + " requiere un "
                            + esperado.getEtiqueta().toLowerCase()
                            + " en ese extremo, pero se recibió "
                            + vertice.getTipoVertice().getEtiqueta().toLowerCase()
                            + " (" + vertice.getId() + ").");
        }
    }

    private void exigirNivel(int nivel, TipoRelacion relacion) {
        if (nivel < 1 || nivel > 5) {
            throw new IllegalArgumentException(
                    "La relación " + relacion.getEtiqueta()
                            + " requiere un nivel entre 1 y 5.");
        }
    }

    public int eliminarConexion(String idOrigen, String idDestino) {
        return red.eliminarArista(idOrigen, idDestino);
    }

    public String describirConexiones(String id) {
        Vertice vertice = red.exigirVertice(id);
        StringBuilder sb = new StringBuilder();
        sb.append("Vértice: ").append(vertice.getNombre())
                .append(" (").append(vertice.getId()).append(") [")
                .append(vertice.getTipoVertice().getEtiqueta()).append("]")
                .append(System.lineSeparator());
        sb.append("Grado de salida: ").append(red.gradoSalida(id))
                .append(" | Grado de entrada: ").append(red.gradoEntrada(id))
                .append(" | Grado total: ").append(red.gradoTotal(id))
                .append(System.lineSeparator());

        sb.append("Conexiones salientes:").append(System.lineSeparator());
        List<Arista> salientes = red.aristasSalida(id);
        if (salientes.isEmpty()) {
            sb.append("  (ninguna)").append(System.lineSeparator());
        } else {
            for (Arista arista : salientes) {
                sb.append("  ").append(arista).append(System.lineSeparator());
            }
        }

        sb.append("Conexiones entrantes:").append(System.lineSeparator());
        List<ConexionEntrante> entrantes = red.aristasEntrada(id);
        if (entrantes.isEmpty()) {
            sb.append("  (ninguna)").append(System.lineSeparator());
        } else {
            for (ConexionEntrante conexion : entrantes) {
                sb.append("  ").append(conexion).append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    /**
     * Ruta con el menor número de conexiones. Se apoya en BFS y en los
     * padres que guarda el recorrido.
     */
    public ResultadoRecorrido rutaMasCorta(String idOrigen, String idDestino) {
        ResultadoRecorrido recorrido = red.bfs(idOrigen);
        if (!recorrido.alcanzado(idDestino)) {
            throw new IllegalArgumentException(
                    "No existe una ruta entre " + idOrigen + " y " + idDestino + ".");
        }
        return recorrido;
    }

    /**
     * Calcula la afinidad de todos los candidatos con una vacante.
     *
     * Para cada competencia exigida se compara el nivel del candidato con el
     * nivel requerido. El porcentaje es el promedio de cumplimiento; una
     * competencia ausente aporta cero.
     */
    public List<ResultadoCompatibilidad> calcularCompatibilidad(String idVacante) {
        Vertice vacante = red.exigirVertice(idVacante);
        if (vacante.getTipoVertice() != TipoVertice.VACANTE) {
            throw new IllegalArgumentException(
                    "La compatibilidad solo se calcula para una vacante.");
        }
        // Las competencias llegan a la vacante mediante aristas HABILITA:
        // competencia -> vacante. Por eso los requisitos se leen en las
        // conexiones entrantes y no en las salientes.
        List<ConexionEntrante> requisitos = new ArrayList<>();
        for (ConexionEntrante conexion : red.aristasEntrada(idVacante)) {
            if (conexion.getArista().getTipo() == TipoRelacion.HABILITA) {
                requisitos.add(conexion);
            }
        }
        if (requisitos.isEmpty()) {
            throw new IllegalStateException(
                    "La vacante " + idVacante + " no tiene competencias exigidas.");
        }

        List<ResultadoCompatibilidad> resultados = new ArrayList<>();
        for (Vertice vertice : red.getVertices()) {
            if (vertice.getTipoVertice() != TipoVertice.CANDIDATO) {
                continue;
            }
            Candidato candidato = (Candidato) vertice;
            Map<String, Integer> niveles = new HashMap<>();
            for (Arista arista : red.aristasSalida(candidato.getId())) {
                if (arista.getTipo() == TipoRelacion.DOMINA) {
                    niveles.put(arista.getDestino().getId(), arista.getNivel());
                }
            }

            double suma = 0;
            int presentes = 0;
            int completos = 0;
            List<String> faltantes = new ArrayList<>();
            List<String> insuficientes = new ArrayList<>();
            for (ConexionEntrante requisito : requisitos) {
                String idCompetencia = requisito.getOrigen().getId();
                int nivelRequerido = requisito.getArista().getNivel();
                int nivelCandidato = niveles.getOrDefault(idCompetencia, 0);
                if (nivelCandidato == 0) {
                    faltantes.add(requisito.getOrigen().getNombre());
                } else {
                    presentes++;
                    if (nivelCandidato >= nivelRequerido) {
                        completos++;
                    } else {
                        insuficientes.add(requisito.getOrigen().getNombre()
                                + " (" + nivelCandidato + "/" + nivelRequerido + ")");
                    }
                    suma += Math.min(1.0,
                            nivelCandidato / (double) nivelRequerido);
                }
            }
            double porcentaje = (suma / requisitos.size()) * 100.0;
            resultados.add(new ResultadoCompatibilidad(candidato, porcentaje,
                    requisitos.size(), presentes, completos, faltantes,
                    insuficientes));
        }

        resultados.sort(Comparator
                .comparingDouble(ResultadoCompatibilidad::getPorcentaje)
                .reversed()
                .thenComparing(resultado -> resultado.getCandidato().getNombre()));
        return resultados;
    }

    public List<List<Vertice>> detectarCiclosRecomendacion() {
        return red.detectarCiclosRecomendacion();
    }

    public Map<TipoElemento, Integer> contarElementosPorTipo() {
        Map<TipoElemento, Integer> conteo = new LinkedHashMap<>();
        for (TipoElemento tipo : TipoElemento.values()) {
            conteo.put(tipo, 0);
        }
        for (ArbolGeneral.Visita<ElementoJerarquia> visita : catalogo.recorridoPreorden()) {
            conteo.merge(visita.getDato().getTipo(), 1, Integer::sum);
        }
        return conteo;
    }

    public List<Vacante> getVacantes() {
        List<Vacante> vacantes = new ArrayList<>();
        for (ArbolGeneral.Visita<ElementoJerarquia> visita : catalogo.recorridoPreorden()) {
            if (visita.getDato() instanceof Vacante vacante) {
                vacantes.add(vacante);
            }
        }
        return vacantes;
    }

    public List<Candidato> getCandidatos() {
        List<Candidato> candidatos = new ArrayList<>();
        for (Vertice vertice : red.getVertices()) {
            if (vertice instanceof Candidato candidato) {
                candidatos.add(candidato);
            }
        }
        return candidatos;
    }

    public List<Competencia> getCompetencias() {
        List<Competencia> competencias = new ArrayList<>();
        for (Vertice vertice : red.getVertices()) {
            if (vertice instanceof Competencia competencia) {
                competencias.add(competencia);
            }
        }
        return competencias;
    }

    /**
     * Comprueba que cada vacante del árbol sea un vértice de la red y que
     * cada vacante de la red exista en el árbol. Es la prueba de integración
     * entre ambas estructuras.
     */
    public String validarIntegracion() {
        Set<String> vacantesArbol = new LinkedHashSet<>();
        for (ArbolGeneral.Visita<ElementoJerarquia> visita : catalogo.recorridoPreorden()) {
            if (visita.getDato() instanceof Vacante vacante) {
                vacantesArbol.add(vacante.getId());
            }
        }
        Set<String> vacantesGrafo = new LinkedHashSet<>();
        for (Vertice vertice : red.getVertices()) {
            if (vertice.getTipoVertice() == TipoVertice.VACANTE) {
                vacantesGrafo.add(vertice.getId());
            }
        }
        List<String> soloArbol = new ArrayList<>(vacantesArbol);
        soloArbol.removeAll(vacantesGrafo);
        List<String> soloGrafo = new ArrayList<>(vacantesGrafo);
        soloGrafo.removeAll(vacantesArbol);

        boolean correcta = soloArbol.isEmpty() && soloGrafo.isEmpty()
                && vacantesArbol.size() == vacantesGrafo.size();
        StringBuilder sb = new StringBuilder();
        sb.append("Vacantes en el árbol: ").append(vacantesArbol.size())
                .append(" | Vacantes en el grafo: ").append(vacantesGrafo.size())
                .append(System.lineSeparator());
        if (correcta) {
            sb.append("Integridad correcta: todas las vacantes están en ambas estructuras.")
                    .append(System.lineSeparator());
        } else {
            sb.append("Integridad con diferencias.").append(System.lineSeparator());
            if (!soloArbol.isEmpty()) {
                sb.append("Solo en el árbol: ").append(soloArbol)
                        .append(System.lineSeparator());
            }
            if (!soloGrafo.isEmpty()) {
                sb.append("Solo en el grafo: ").append(soloGrafo)
                        .append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    public String resumenRed() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vértices: ").append(red.getCantidadVertices())
                .append(" | Aristas: ").append(red.getCantidadAristas())
                .append(System.lineSeparator());
        sb.append("Vértices por tipo:").append(System.lineSeparator());
        for (Map.Entry<TipoVertice, Integer> entrada
                : red.contarVerticesPorTipo().entrySet()) {
            sb.append("  ").append(entrada.getKey().getEtiqueta())
                    .append(": ").append(entrada.getValue())
                    .append(System.lineSeparator());
        }
        sb.append("Aristas por tipo:").append(System.lineSeparator());
        for (Map.Entry<TipoRelacion, Integer> entrada
                : red.contarAristasPorTipo().entrySet()) {
            sb.append("  ").append(entrada.getKey().getEtiqueta())
                    .append(": ").append(entrada.getValue())
                    .append(System.lineSeparator());
        }
        return sb.toString();
    }

    public String informacionCompleta() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== CATÁLOGO JERÁRQUICO ===").append(System.lineSeparator());
        sb.append(catalogo.representacionTexto()).append(System.lineSeparator());

        sb.append("=== ESTADÍSTICAS DEL ÁRBOL ===").append(System.lineSeparator());
        sb.append("Nodos: ").append(catalogo.getTamano())
                .append(" | Altura (aristas): ").append(catalogo.altura())
                .append(" | Niveles: ").append(catalogo.altura() + 1)
                .append(" | Hojas: ").append(catalogo.contarHojas())
                .append(System.lineSeparator());
        for (Map.Entry<TipoElemento, Integer> entrada
                : contarElementosPorTipo().entrySet()) {
            sb.append("  ").append(entrada.getKey().getEtiqueta())
                    .append(": ").append(entrada.getValue())
                    .append(System.lineSeparator());
        }

        sb.append("=== RED DE TALENTO ===").append(System.lineSeparator());
        sb.append(resumenRed());
        sb.append("=== INTEGRACIÓN ÁRBOL-GRAFO ===").append(System.lineSeparator());
        sb.append(validarIntegracion());
        return sb.toString();
    }
}
