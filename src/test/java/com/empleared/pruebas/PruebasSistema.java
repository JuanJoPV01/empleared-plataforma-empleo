package com.empleared.pruebas;

import com.empleared.arbol.ArbolGeneral;
import com.empleared.dominio.Candidato;
import com.empleared.dominio.ElementoJerarquia;
import com.empleared.dominio.TipoRelacion;
import com.empleared.dominio.TipoVertice;
import com.empleared.dominio.Vacante;
import com.empleared.dominio.Vertice;
import com.empleared.grafo.ResultadoRecorrido;
import com.empleared.servicio.DatosDemo;
import com.empleared.servicio.ResultadoCompatibilidad;
import com.empleared.servicio.ResultadoEliminacion;
import com.empleared.servicio.SistemaEmpleo;

import java.util.List;
import java.util.Map;

/**
 * Pruebas de integración sin dependencias externas.
 *
 * Se ejecutan con:
 *   java -cp out;out-test com.empleared.pruebas.PruebasSistema
 *
 * Cada sección crea un sistema nuevo para que una prueba destructiva no
 * altere las siguientes.
 */
public class PruebasSistema {

    private static int total = 0;
    private static int fallos = 0;

    public static void main(String[] args) {
        probarArbol();
        probarGrafo();
        probarRecorridos();
        probarRutasYCiclos();
        probarCompatibilidad();
        probarIntegracion();
        System.out.println();
        System.out.println("============================================================");
        System.out.println("RESULTADO: " + (total - fallos) + "/" + total
                + " verificaciones correctas; fallos: " + fallos);
        System.out.println("============================================================");
        if (fallos > 0) {
            System.exit(1);
        }
    }

    private static void probarArbol() {
        seccion("PRUEBAS DEL ÁRBOL");
        SistemaEmpleo sistema = DatosDemo.crearSistemaCompleto();

        verificar("Tamaño del catálogo", sistema.getCatalogo().getTamano() == 35,
                "35 nodos", sistema.getCatalogo().getTamano() + " nodos");
        verificar("Altura del árbol", sistema.getCatalogo().altura() == 4,
                "4 aristas", sistema.getCatalogo().altura() + " aristas");
        verificar("Niveles del árbol", sistema.getCatalogo().altura() + 1 == 5,
                "5 niveles (0 a 4)", (sistema.getCatalogo().altura() + 1) + " niveles");
        verificar("Hojas del árbol", sistema.getCatalogo().contarHojas() == 12,
                "12 vacantes hoja", sistema.getCatalogo().contarHojas() + " hojas");
        verificar("Raíz", sistema.getCatalogo().getRaiz().getDato().getId()
                        .equals(SistemaEmpleo.ID_RAIZ),
                "PLA-001", sistema.getCatalogo().getRaiz().getDato().getId());

        verificar("Buscar VAC-001", sistema.buscarElemento("VAC-001") != null,
                "encontrado", "encontrado");
        verificar("Buscar inexistente VAC-999",
                sistema.buscarElemento("VAC-999") == null,
                "null", "null");
        verificar("Nivel de VAC-001", sistema.getCatalogo().nivel("VAC-001") == 4,
                "4", String.valueOf(sistema.getCatalogo().nivel("VAC-001")));
        verificar("Nivel de SEC-TI", sistema.getCatalogo().nivel("SEC-TI") == 1,
                "1", String.valueOf(sistema.getCatalogo().nivel("SEC-TI")));
        verificar("Padre de CAR-TI-BACK",
                sistema.getCatalogo().padre("CAR-TI-BACK").getId().equals("ARE-TI-DES"),
                "ARE-TI-DES", sistema.getCatalogo().padre("CAR-TI-BACK").getId());
        verificar("Hijos de ARE-TI-DES",
                sistema.getCatalogo().hijos("ARE-TI-DES").size() == 2,
                "2 cargos", sistema.getCatalogo().hijos("ARE-TI-DES").size() + " cargos");
        verificar("Altura de CAR-TI-BACK",
                sistema.getCatalogo().altura("CAR-TI-BACK") == 1,
                "1 arista", sistema.getCatalogo().altura("CAR-TI-BACK") + " aristas");
        verificar("Altura de ARE-TI-DES",
                sistema.getCatalogo().altura("ARE-TI-DES") == 2,
                "2 aristas", sistema.getCatalogo().altura("ARE-TI-DES") + " aristas");
        verificar("Ruta a VAC-001",
                sistema.getCatalogo().rutaDesdeRaiz("VAC-001").size() == 5,
                "5 elementos", sistema.getCatalogo().rutaDesdeRaiz("VAC-001").size()
                        + " elementos");

        List<ArbolGeneral.Visita<ElementoJerarquia>> preorden =
                sistema.getCatalogo().recorridoPreorden();
        List<ArbolGeneral.Visita<ElementoJerarquia>> postorden =
                sistema.getCatalogo().recorridoPostorden();
        List<ArbolGeneral.Visita<ElementoJerarquia>> niveles =
                sistema.getCatalogo().recorridoPorNiveles();
        verificar("Preorden: primero la raíz",
                preorden.get(0).getDato().getId().equals(SistemaEmpleo.ID_RAIZ),
                "PLA-001", preorden.get(0).getDato().getId());
        verificar("Postorden: raíz al final",
                postorden.get(postorden.size() - 1).getDato().getId()
                        .equals(SistemaEmpleo.ID_RAIZ),
                "PLA-001", postorden.get(postorden.size() - 1).getDato().getId());
        verificar("Por niveles: 35 nodos y raíz primero",
                niveles.size() == 35
                        && niveles.get(0).getDato().getId().equals(SistemaEmpleo.ID_RAIZ),
                "35 nodos", niveles.size() + " nodos");
        verificar("Por niveles: nivel 1 tiene 4 sectores",
                niveles.stream().filter(v -> v.getNivel() == 1).count() == 4,
                "4", String.valueOf(niveles.stream()
                        .filter(v -> v.getNivel() == 1).count()));

        System.out.println("  Preorden (primeros 8): " + ids(preorden, 8));
        System.out.println("  Postorden (últimos 5): " + ids(
                postorden.subList(Math.max(0, postorden.size() - 5), postorden.size()),
                5));
        System.out.println("  Por niveles (primeros 8): " + ids(niveles, 8));

        // Modificación: el mismo objeto se refleja en el árbol y en el grafo.
        sistema.modificarElemento("VAC-001", "Desarrollador Java Lead",
                "Rol senior con liderazgo técnico.");
        verificar("Modificar nombre en el árbol",
                sistema.buscarElemento("VAC-001").getNombre()
                        .equals("Desarrollador Java Lead"),
                "Desarrollador Java Lead",
                sistema.buscarElemento("VAC-001").getNombre());
        verificar("Modificar se refleja en el grafo",
                sistema.getRed().exigirVertice("VAC-001").getNombre()
                        .equals("Desarrollador Java Lead"),
                "Desarrollador Java Lead",
                sistema.getRed().exigirVertice("VAC-001").getNombre());

        // Inserción de una vacante en un nivel profundo y su retiro.
        sistema.registrarVacante("CAR-TI-BACK", "VAC-013",
                "Desarrollador Mobile", "Nueva vacante de prueba.",
                6_000_000, "Remota", 2);
        verificar("Insertar VAC-013 en el árbol",
                sistema.getCatalogo().getTamano() == 36
                        && sistema.getCatalogo().nivel("VAC-013") == 4,
                "36 nodos y nivel 4",
                sistema.getCatalogo().getTamano() + " nodos y nivel "
                        + sistema.getCatalogo().nivel("VAC-013"));
        verificar("Insertar VAC-013 también en el grafo",
                sistema.getRed().existeVertice("VAC-013")
                        && sistema.getRed().getCantidadVertices() == 39,
                "39 vértices", sistema.getRed().getCantidadVertices() + " vértices");
        ResultadoEliminacion retiro = sistema.eliminarElemento("VAC-013");
        verificar("Eliminar VAC-013 del árbol y del grafo",
                sistema.getCatalogo().getTamano() == 35
                        && sistema.getRed().getCantidadVertices() == 38
                        && !sistema.getRed().existeVertice("VAC-013")
                        && retiro.getElementosEliminados().size() == 1,
                "35 nodos, 38 vértices",
                sistema.getCatalogo().getTamano() + " nodos, "
                        + sistema.getRed().getCantidadVertices() + " vértices");

        // Eliminación de un cargo con una vacante: se elimina el subárbol y
        // se retira la vacante de la red con sus cinco conexiones.
        ResultadoEliminacion eliminacion = sistema.eliminarElemento("CAR-TI-PENTEST");
        verificar("Eliminar cargo con vacante: subárbol",
                eliminacion.getElementosEliminados().size() == 2
                        && sistema.getCatalogo().getTamano() == 33,
                "2 nodos eliminados, 33 restantes",
                eliminacion.getElementosEliminados().size()
                        + " eliminados, " + sistema.getCatalogo().getTamano()
                        + " restantes");
        verificar("Eliminar cargo con vacante: grafo consistente",
                !sistema.getRed().existeVertice("VAC-005")
                        && sistema.getRed().getCantidadVertices() == 37
                        && sistema.getRed().getCantidadAristas() == 77
                        && eliminacion.getAristasRetiradas() == 3,
                "VAC-005 fuera, 37 vértices, 77 aristas",
                "VAC-005 fuera=" + !sistema.getRed().existeVertice("VAC-005")
                        + ", " + sistema.getRed().getCantidadVertices()
                        + " vértices, " + sistema.getRed().getCantidadAristas()
                        + " aristas");
        System.out.println("  Vacantes retiradas: "
                + eliminacion.getVacantesRetiradas());
    }

    private static void probarGrafo() {
        seccion("PRUEBAS DEL GRAFO");
        SistemaEmpleo sistema = DatosDemo.crearSistemaCompleto();
        verificar("Vértices de la red", sistema.getRed().getCantidadVertices() == 38,
                "38", sistema.getRed().getCantidadVertices() + "");
        verificar("Aristas de la red", sistema.getRed().getCantidadAristas() == 80,
                "80", sistema.getRed().getCantidadAristas() + "");
        Map<TipoVertice, Integer> vertices = sistema.getRed().contarVerticesPorTipo();
        verificar("Vértices por tipo",
                vertices.get(TipoVertice.CANDIDATO) == 11
                        && vertices.get(TipoVertice.COMPETENCIA) == 15
                        && vertices.get(TipoVertice.VACANTE) == 12,
                "11 candidatos, 15 competencias, 12 vacantes",
                vertices.get(TipoVertice.CANDIDATO) + ", "
                        + vertices.get(TipoVertice.COMPETENCIA) + ", "
                        + vertices.get(TipoVertice.VACANTE));
        Map<TipoRelacion, Integer> aristas = sistema.getRed().contarAristasPorTipo();
        verificar("Aristas por tipo",
                aristas.get(TipoRelacion.DOMINA) == 35
                        && aristas.get(TipoRelacion.HABILITA) == 26
                        && aristas.get(TipoRelacion.POSTULA) == 13
                        && aristas.get(TipoRelacion.RECOMIENDA) == 6,
                "35 domina, 26 habilita, 13 postula, 6 recomienda",
                aristas.get(TipoRelacion.DOMINA) + ", "
                        + aristas.get(TipoRelacion.HABILITA) + ", "
                        + aristas.get(TipoRelacion.POSTULA) + ", "
                        + aristas.get(TipoRelacion.RECOMIENDA));

        verificar("Grado de CAN-001",
                sistema.getRed().gradoSalida("CAN-001") == 7
                        && sistema.getRed().gradoEntrada("CAN-001") == 1
                        && sistema.getRed().gradoTotal("CAN-001") == 8,
                "salida 7, entrada 1, total 8",
                "salida " + sistema.getRed().gradoSalida("CAN-001")
                        + ", entrada " + sistema.getRed().gradoEntrada("CAN-001")
                        + ", total " + sistema.getRed().gradoTotal("CAN-001"));
        verificar("Grado de VAC-001",
                sistema.getRed().gradoSalida("VAC-001") == 0
                        && sistema.getRed().gradoEntrada("VAC-001") == 4
                        && sistema.getRed().gradoTotal("VAC-001") == 4,
                "salida 0, entrada 4, total 4",
                "salida " + sistema.getRed().gradoSalida("VAC-001")
                        + ", entrada " + sistema.getRed().gradoEntrada("VAC-001")
                        + ", total " + sistema.getRed().gradoTotal("VAC-001"));
        verificar("Grado de COM-003 (SQL)",
                sistema.getRed().gradoSalida("COM-003") == 6
                        && sistema.getRed().gradoEntrada("COM-003") == 6
                        && sistema.getRed().gradoTotal("COM-003") == 12,
                "salida 6, entrada 6, total 12",
                "salida " + sistema.getRed().gradoSalida("COM-003")
                        + ", entrada " + sistema.getRed().gradoEntrada("COM-003")
                        + ", total " + sistema.getRed().gradoTotal("COM-003"));
        verificar("Candidato aislado CAN-011",
                sistema.getRed().gradoTotal("CAN-011") == 0,
                "grado 0", "grado "
                        + sistema.getRed().gradoTotal("CAN-011"));

        verificar("Conexión directa CAN-001 -> VAC-001",
                sistema.getRed().conexionDirecta("CAN-001", "VAC-001"),
                "true", "true");
        verificar("Conexión inversa VAC-001 -> CAN-001",
                !sistema.getRed().conexionDirecta("VAC-001", "CAN-001"),
                "false", "false");
        verificar("Conexión inexistente CAN-001 -> VAC-006",
                !sistema.getRed().conexionDirecta("CAN-001", "VAC-006"),
                "false", "false");
        verificar("Vecinos de CAN-001",
                sistema.getRed().vecinosSalida("CAN-001").size() == 7,
                "7 vecinos",
                sistema.getRed().vecinosSalida("CAN-001").size() + " vecinos");
        verificar("Entradas de VAC-001",
                sistema.getRed().aristasEntrada("VAC-001").size() == 4,
                "4 entradas",
                sistema.getRed().aristasEntrada("VAC-001").size() + " entradas");

        // Alta de un candidato y de una conexión, seguida de eliminación.
        Candidato nuevo = sistema.registrarCandidato("CAN-012", "Candidato Prueba",
                "prueba@example.com", "Bogotá", 1);
        sistema.crearConexion("CAN-012", "COM-001", TipoRelacion.DOMINA, 3);
        verificar("Agregar candidato y conexión",
                sistema.getRed().getCantidadVertices() == 39
                        && sistema.getRed().gradoSalida("CAN-012") == 1
                        && sistema.getRed().getCantidadAristas() == 81,
                "39 vértices, 81 aristas",
                sistema.getRed().getCantidadVertices() + " vértices, "
                        + sistema.getRed().getCantidadAristas() + " aristas");
        int retiradas = sistema.getRed().eliminarVertice(nuevo.getId());
        verificar("Eliminar vértice con conexiones",
                retiradas == 1
                        && sistema.getRed().getCantidadVertices() == 38
                        && sistema.getRed().getCantidadAristas() == 80,
                "1 arista retirada, 38 vértices, 80 aristas",
                retiradas + " arista, " + sistema.getRed().getCantidadVertices()
                        + " vértices, " + sistema.getRed().getCantidadAristas()
                        + " aristas");

        esperarError("Relación con dirección incoherente",
                () -> sistema.crearConexion("VAC-001", "CAN-001",
                        TipoRelacion.POSTULA, 0));
        esperarError("Conexión duplicada",
                () -> sistema.crearConexion("CAN-001", "COM-001",
                        TipoRelacion.DOMINA, 5));

        int eliminadasSql = sistema.getRed().eliminarVertice("COM-003");
        verificar("Eliminar competencia con 12 conexiones",
                eliminadasSql == 12
                        && sistema.getRed().getCantidadVertices() == 37
                        && sistema.getRed().getCantidadAristas() == 68,
                "12 aristas, 37 vértices, 68 aristas",
                eliminadasSql + " aristas, "
                        + sistema.getRed().getCantidadVertices() + " vértices, "
                        + sistema.getRed().getCantidadAristas() + " aristas");
    }

    private static void probarRecorridos() {
        seccion("PRUEBAS DE BFS Y DFS");
        SistemaEmpleo sistema = DatosDemo.crearSistemaCompleto();
        ResultadoRecorrido bfs = sistema.getRed().bfs("CAN-001");
        ResultadoRecorrido dfs = sistema.getRed().dfs("CAN-001");

        verificar("BFS: 18 vértices alcanzables",
                bfs.getCantidadVisitados() == 18,
                "18", bfs.getCantidadVisitados() + "");
        verificar("BFS: niveles de distancia",
                bfs.getNivel("CAN-001") == 0
                        && bfs.getNivel("COM-001") == 1
                        && bfs.getNivel("CAN-002") == 1
                        && bfs.getNivel("VAC-003") == 2
                        && bfs.getNivel("VAC-005") == 3
                        && bfs.getNivel("CAN-004") == 3,
                "0, 1, 1, 2, 3, 3",
                bfs.getNivel("CAN-001") + ", " + bfs.getNivel("COM-001")
                        + ", " + bfs.getNivel("CAN-002") + ", "
                        + bfs.getNivel("VAC-003") + ", "
                        + bfs.getNivel("VAC-005") + ", "
                        + bfs.getNivel("CAN-004"));
        verificar("BFS: no alcanza al candidato aislado",
                !bfs.alcanzado("CAN-011"), "false", "false");
        verificar("BFS: no alcanza la vacante de enfermería",
                !bfs.alcanzado("VAC-006"), "false", "false");
        verificar("DFS: mismo conjunto alcanzable",
                dfs.getCantidadVisitados() == 18,
                "18", dfs.getCantidadVisitados() + "");
        verificar("BFS y DFS producen órdenes diferentes",
                !bfs.getOrden().equals(dfs.getOrden()),
                "órdenes distintos", "órdenes distintos");

        List<Vertice> camino = bfs.caminoA("VAC-005");
        verificar("Camino BFS CAN-001 -> VAC-005",
                camino.size() == 4
                        && bfs.aristasCaminoA("VAC-005").size() == 3
                        && camino.get(0).getId().equals("CAN-001")
                        && camino.get(camino.size() - 1).getId().equals("VAC-005"),
                "4 vértices, 3 conexiones",
                camino.size() + " vértices, "
                        + bfs.aristasCaminoA("VAC-005").size() + " conexiones");
        System.out.println("  BFS desde CAN-001: " + idsVertices(bfs.getOrden(), 12));
        System.out.println("  DFS desde CAN-001: " + idsVertices(dfs.getOrden(), 12));
        System.out.println("  Camino BFS a VAC-005: " + idsVertices(camino, 10));
    }

    private static void probarRutasYCiclos() {
        seccion("PRUEBAS DE RUTA Y CICLOS");
        SistemaEmpleo sistema = DatosDemo.crearSistemaCompleto();
        ResultadoRecorrido ruta = sistema.rutaMasCorta("CAN-001", "VAC-005");
        verificar("Ruta más corta CAN-001 -> VAC-005",
                ruta.aristasCaminoA("VAC-005").size() == 3,
                "3 conexiones",
                ruta.aristasCaminoA("VAC-005").size() + " conexiones");
        ResultadoRecorrido sinRuta = sistema.getRed().bfs("CAN-001");
        verificar("Ruta inexistente CAN-001 -> VAC-006",
                !sinRuta.alcanzado("VAC-006"), "sin ruta", "sin ruta");
        esperarError("rutaMasCorta informa ausencia de camino",
                () -> sistema.rutaMasCorta("CAN-001", "VAC-006"));

        List<List<Vertice>> ciclos = sistema.detectarCiclosRecomendacion();
        verificar("Ciclo de recomendaciones detectado",
                ciclos.size() == 1 && ciclos.get(0).size() == 5,
                "1 ciclo de 4 candidatos",
                ciclos.size() + " ciclo(s)");
        if (!ciclos.isEmpty()) {
            System.out.println("  Ciclo: " + idsVertices(ciclos.get(0), 10));
        }

        sistema.eliminarConexion("CAN-004", "CAN-001");
        verificar("Al romper la recomendación desaparece el ciclo",
                sistema.detectarCiclosRecomendacion().isEmpty(),
                "0 ciclos", sistema.detectarCiclosRecomendacion().size() + " ciclos");
    }

    private static void probarCompatibilidad() {
        seccion("PRUEBAS DE COMPATIBILIDAD");
        SistemaEmpleo sistema = DatosDemo.crearSistemaCompleto();
        List<ResultadoCompatibilidad> vacante1 =
                sistema.calcularCompatibilidad("VAC-001");
        verificar("Compatibilidad VAC-001: 11 candidatos",
                vacante1.size() == 11, "11", vacante1.size() + "");
        verificar("Mejor candidato para VAC-001",
                vacante1.get(0).getCandidato().getId().equals("CAN-001")
                        && Math.abs(vacante1.get(0).getPorcentaje() - 100.0) < 0.01,
                "CAN-001 con 100%",
                vacante1.get(0).getCandidato().getId() + " con "
                        + vacante1.get(0).getPorcentaje() + "%");
        verificar("Segundo candidato para VAC-001",
                vacante1.get(1).getCandidato().getId().equals("CAN-002")
                        && Math.abs(vacante1.get(1).getPorcentaje() - 60.0) < 0.01,
                "CAN-002 con 60%",
                vacante1.get(1).getCandidato().getId() + " con "
                        + vacante1.get(1).getPorcentaje() + "%");
        verificar("Compatibilidad VAC-010: mejor CAN-009",
                sistema.calcularCompatibilidad("VAC-010").get(0)
                        .getCandidato().getId().equals("CAN-009"),
                "CAN-009", sistema.calcularCompatibilidad("VAC-010").get(0)
                        .getCandidato().getId());
        verificar("Compatibilidad VAC-012: mejor CAN-010",
                sistema.calcularCompatibilidad("VAC-012").get(0)
                        .getCandidato().getId().equals("CAN-010"),
                "CAN-010", sistema.calcularCompatibilidad("VAC-012").get(0)
                        .getCandidato().getId());
        System.out.println("  Top 5 para VAC-001:");
        for (int i = 0; i < Math.min(5, vacante1.size()); i++) {
            ResultadoCompatibilidad r = vacante1.get(i);
            System.out.println("    " + (i + 1) + ". " + r.getCandidato().getNombre()
                    + " (" + r.getCandidato().getId() + "): "
                    + String.format("%.1f", r.getPorcentaje()) + "% | cubiertas "
                    + r.getCompetenciasPresentes() + "/" + r.getRequisitos()
                    + " | nivel completo " + r.getNivelesCompletos()
                    + "/" + r.getRequisitos());
        }
    }

    private static void probarIntegracion() {
        seccion("PRUEBAS DE INTEGRACIÓN ÁRBOL-GRAFO");
        SistemaEmpleo sistema = DatosDemo.crearSistemaCompleto();
        verificar("Integridad de vacantes",
                sistema.validarIntegracion().contains("Integridad correcta"),
                "Integridad correcta", sistema.validarIntegracion().trim());
        verificar("Misma instancia de VAC-001 en árbol y grafo",
                sistema.getCatalogo().buscar("VAC-001").getDato()
                        == sistema.getRed().exigirVertice("VAC-001"),
                "mismo objeto", "mismo objeto");
        verificar("12 vacantes en árbol y 12 en grafo",
                sistema.getVacantes().size() == 12
                        && sistema.getRed().contarVerticesPorTipo()
                        .get(TipoVertice.VACANTE) == 12,
                "12 y 12", sistema.getVacantes().size() + " y "
                        + sistema.getRed().contarVerticesPorTipo()
                        .get(TipoVertice.VACANTE));

        Vacante nueva = sistema.registrarVacante("CAR-TI-BACK", "VAC-014",
                "Arquitecto de Software", "Vacante de integración.",
                9_500_000, "Híbrida", 6);
        verificar("Vacante nueva en árbol y grafo",
                sistema.getCatalogo().existe("VAC-014")
                        && sistema.getRed().existeVertice("VAC-014"),
                "presente en ambos", "presente en ambos");
        sistema.crearConexion("COM-001", nueva.getId(),
                TipoRelacion.HABILITA, 5);
        verificar("Competencia conectada a la vacante nueva",
                sistema.getRed().gradoEntrada("VAC-014") == 1,
                "1 entrada", sistema.getRed().gradoEntrada("VAC-014") + " entrada");
        sistema.eliminarElemento("VAC-014");
        verificar("Retiro de la vacante nueva deja integridad",
                sistema.validarIntegracion().contains("Integridad correcta")
                        && !sistema.getRed().existeVertice("VAC-014"),
                "integridad correcta", "integridad correcta");

        esperarError("Jerarquía inválida: cargo bajo sector",
                () -> sistema.registrarCargo("SEC-TI", "CAR-X", "Cargo X",
                        "No debería permitirse."));
        esperarError("Relación inválida: vacante domina competencia",
                () -> sistema.crearConexion("VAC-001", "COM-001",
                        TipoRelacion.DOMINA, 5));
    }

    private static void seccion(String titulo) {
        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.println(titulo);
        System.out.println("------------------------------------------------------------");
    }

    private static void verificar(String nombre,
                                  boolean condicion,
                                  String esperado,
                                  String obtenido) {
        total++;
        if (condicion) {
            System.out.println("[OK]    " + nombre + " | esperado: "
                    + esperado + " | obtenido: " + obtenido);
        } else {
            fallos++;
            System.out.println("[FALLO] " + nombre + " | esperado: "
                    + esperado + " | obtenido: " + obtenido);
        }
    }

    private static void esperarError(String nombre, Runnable accion) {
        total++;
        try {
            accion.run();
            fallos++;
            System.out.println("[FALLO] " + nombre
                    + " | se esperaba una excepción y no ocurrió.");
        } catch (RuntimeException ex) {
            System.out.println("[OK]    " + nombre + " | excepción controlada: "
                    + ex.getMessage());
        }
    }

    private static String ids(List<ArbolGeneral.Visita<ElementoJerarquia>> visitas,
                              int limite) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(limite, visitas.size()); i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(visitas.get(i).getDato().getId());
        }
        return sb.toString();
    }

    private static String idsVertices(List<Vertice> vertices, int limite) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(limite, vertices.size()); i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(vertices.get(i).getId());
        }
        return sb.toString();
    }
}
