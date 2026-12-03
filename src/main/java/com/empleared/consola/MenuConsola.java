package com.empleared.consola;

import com.empleared.arbol.ArbolGeneral;
import com.empleared.arbol.NodoArbol;
import com.empleared.dominio.Candidato;
import com.empleared.dominio.Competencia;
import com.empleared.dominio.ElementoJerarquia;
import com.empleared.dominio.Identificable;
import com.empleared.dominio.TipoRelacion;
import com.empleared.dominio.Vacante;
import com.empleared.dominio.Vertice;
import com.empleared.grafo.Arista;
import com.empleared.grafo.ResultadoRecorrido;
import com.empleared.servicio.ResultadoCompatibilidad;
import com.empleared.servicio.ResultadoEliminacion;
import com.empleared.servicio.SistemaEmpleo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Menú de consola contextualizado para EmpleaRed.
 *
 * Todas las opciones usan vocabulario del problema (sectores, cargos,
 * vacantes, candidatos, competencias) y no nombres genéricos como "nodo 1" o
 * "arista 2".
 */
public class MenuConsola {

    private final SistemaEmpleo sistema;
    private final Consola consola;
    private final boolean pausas;

    public MenuConsola(SistemaEmpleo sistema, Consola consola, boolean pausas) {
        this.sistema = sistema;
        this.consola = consola;
        this.pausas = pausas;
    }

    public void ejecutar() {
        boolean salir = false;
        while (!salir) {
            mostrarMenu();
            int opcion = consola.leerEnteroEnRango("Seleccione una opción: ", 0, 18);
            if (opcion < 0) {
                consola.linea();
                consola.linea("Entrada finalizada.");
                break;
            }
            try {
                switch (opcion) {
                    case 1 -> mostrarCatalogo();
                    case 2 -> registrarElementoJerarquico();
                    case 3 -> buscarElemento();
                    case 4 -> modificarElemento();
                    case 5 -> eliminarElemento();
                    case 6 -> consultarRelacionesArbol();
                    case 7 -> recorridosArbol();
                    case 8 -> mostrarRed();
                    case 9 -> registrarElementoRed();
                    case 10 -> crearConexion();
                    case 11 -> eliminarConexion();
                    case 12 -> consultarConexiones();
                    case 13 -> ejecutarBfs();
                    case 14 -> ejecutarDfs();
                    case 15 -> buscarRuta();
                    case 16 -> calcularCompatibilidad();
                    case 17 -> detectarCiclos();
                    case 18 -> informacionCompleta();
                    case 0 -> salir = true;
                    default -> consola.error("Opción no válida.");
                }
            } catch (RuntimeException ex) {
                consola.error(ex.getMessage());
            }
            if (!salir && pausas) {
                consola.pausa();
            }
        }
        consola.linea();
        consola.linea("Gracias por usar EmpleaRed.");
    }

    private void mostrarMenu() {
        consola.linea();
        consola.linea("================================================================================");
        consola.linea("  EMPLEARED - PLATAFORMA DE EMPLEO");
        consola.linea("  Sectores, áreas, cargos y vacantes conectados con el talento");
        consola.linea("================================================================================");
        consola.linea("Catálogo: " + sistema.getCatalogo().getTamano()
                + " nodos | Red: " + sistema.getRed().getCantidadVertices()
                + " vértices y " + sistema.getRed().getCantidadAristas() + " conexiones");
        consola.linea("--------------------------------------------------------------------------------");
        consola.linea(" 1. Ver catálogo jerárquico (árbol)");
        consola.linea(" 2. Registrar sector / área / cargo / vacante");
        consola.linea(" 3. Buscar elemento del catálogo");
        consola.linea(" 4. Modificar elemento del catálogo");
        consola.linea(" 5. Eliminar elemento del catálogo (subárbol)");
        consola.linea(" 6. Consultar hijos, padre, nivel y altura");
        consola.linea(" 7. Recorridos del árbol");
        consola.linea(" 8. Ver red de talento (adyacencias)");
        consola.linea(" 9. Registrar candidato o competencia");
        consola.linea("10. Crear conexión laboral");
        consola.linea("11. Eliminar conexión");
        consola.linea("12. Consultar conexiones y grado");
        consola.linea("13. Ejecutar BFS");
        consola.linea("14. Ejecutar DFS");
        consola.linea("15. Buscar ruta más corta");
        consola.linea("16. Calcular compatibilidad con una vacante");
        consola.linea("17. Detectar ciclos de recomendación");
        consola.linea("18. Mostrar información completa del sistema");
        consola.linea(" 0. Salir");
        consola.linea("--------------------------------------------------------------------------------");
    }

    private void mostrarCatalogo() {
        consola.titulo("Catálogo jerárquico de EmpleaRed");
        consola.texto(sistema.getCatalogo().representacionTexto());
        consola.linea();
        consola.linea("Nodos: " + sistema.getCatalogo().getTamano()
                + " | Altura (aristas): " + sistema.getCatalogo().altura()
                + " | Niveles (raíz = 0): " + (sistema.getCatalogo().altura() + 1)
                + " | Hojas: " + sistema.getCatalogo().contarHojas());
    }

    private void registrarElementoJerarquico() {
        consola.titulo("Registrar elemento del catálogo");
        consola.linea("1. Sector (hijo de la plataforma)");
        consola.linea("2. Área (hija de un sector)");
        consola.linea("3. Cargo (hijo de un área)");
        consola.linea("4. Vacante (hija de un cargo; también entra a la red)");
        consola.linea("0. Volver");
        int tipo = consola.leerEnteroEnRango("Tipo de elemento: ", 0, 4);
        if (tipo <= 0) {
            return;
        }

        String pistaPadre = switch (tipo) {
            case 1 -> "ID de la plataforma (" + SistemaEmpleo.ID_RAIZ + ")";
            case 2 -> "ID de un sector";
            case 3 -> "ID de un área";
            default -> "ID de un cargo";
        };
        String idPadre = consola.leerLinea("ID del padre (" + pistaPadre + "): ");
        if (idPadre == null) {
            return;
        }
        if (idPadre.isBlank() && tipo == 1) {
            idPadre = SistemaEmpleo.ID_RAIZ;
        }
        if (idPadre.isBlank()) {
            consola.error("Debe indicar el padre.");
            return;
        }

        String id = consola.leerObligatorio("ID del nuevo elemento: ");
        if (id == null) {
            return;
        }
        String nombre = consola.leerObligatorio("Nombre: ");
        if (nombre == null) {
            return;
        }
        String descripcion = consola.leerLinea("Descripción (opcional): ");
        if (descripcion == null) {
            return;
        }

        ElementoJerarquia creado;
        switch (tipo) {
            case 1 -> creado = sistema.registrarSector(idPadre, id, nombre, descripcion);
            case 2 -> creado = sistema.registrarArea(idPadre, id, nombre, descripcion);
            case 3 -> creado = sistema.registrarCargo(idPadre, id, nombre, descripcion);
            case 4 -> {
                double salario = leerSalarioObligatorio();
                if (salario < 0) {
                    return;
                }
                String modalidad = consola.leerObligatorio(
                        "Modalidad (Presencial/Híbrida/Remota): ");
                if (modalidad == null) {
                    return;
                }
                int experiencia = consola.leerEnteroEnRango(
                        "Años de experiencia requeridos: ", 0, 60);
                if (experiencia < 0) {
                    return;
                }
                creado = sistema.registrarVacante(idPadre, id, nombre,
                        descripcion, salario, modalidad, experiencia);
            }
            default -> throw new IllegalStateException("Tipo no válido.");
        }

        consola.exito("Elemento registrado: " + creado);
        consola.linea("Nivel: " + sistema.getCatalogo().nivel(creado.getId())
                + " | Nodos del catálogo: " + sistema.getCatalogo().getTamano());
        if (creado instanceof Vacante) {
            consola.linea("La vacante también quedó registrada como vértice de la red.");
        }
    }

    private double leerSalarioObligatorio() {
        while (true) {
            double salario = consola.leerDecimal("Salario mensual en COP: ");
            if (salario < 0) {
                return -1;
            }
            if (salario > 0) {
                return salario;
            }
            consola.error("El salario debe ser mayor que cero.");
        }
    }

    private void buscarElemento() {
        consola.titulo("Buscar elemento del catálogo");
        String id = consola.leerObligatorio("ID a buscar: ");
        if (id == null) {
            return;
        }
        NodoArbol<ElementoJerarquia> nodo = sistema.buscarNodo(id);
        if (nodo == null) {
            consola.error("No existe un elemento con identificador " + id + ".");
            consola.linea("Puede consultar los identificadores en la opción 1.");
            return;
        }
        ElementoJerarquia elemento = nodo.getDato();
        consola.exito("Elemento encontrado.");
        consola.linea("Datos: " + elemento);
        consola.linea("Tipo: " + elemento.getTipo().getEtiqueta());
        consola.linea("Descripción: "
                + (elemento.getDescripcion().isBlank() ? "(sin descripción)"
                : elemento.getDescripcion()));
        consola.linea("Nivel (raíz = 0): " + sistema.getCatalogo().nivel(id));
        ElementoJerarquia padre = sistema.getCatalogo().padre(id);
        consola.linea("Padre: " + (padre == null ? "(raíz del catálogo)" : padre));
        consola.linea("Hijos directos: " + formatearLista(sistema.getCatalogo().hijos(id)));
        consola.linea("Altura del subárbol (aristas): "
                + sistema.getCatalogo().altura(id));
        consola.linea("Ruta desde la raíz: "
                + formatearRuta(sistema.getCatalogo().rutaDesdeRaiz(id)));
        consola.linea("¿Es hoja? " + (nodo.esHoja() ? "Sí" : "No"));
        if (elemento instanceof Vacante vacante) {
            consola.linea("Salario: $" + String.format(Locale.forLanguageTag("es-CO"),
                    "%,.0f", vacante.getSalario()));
            consola.linea("Modalidad: " + vacante.getModalidad()
                    + " | Experiencia: " + vacante.getExperienciaAnios() + " años");
        }
    }

    private void modificarElemento() {
        consola.titulo("Modificar elemento del catálogo");
        String id = consola.leerObligatorio("ID del elemento a modificar: ");
        if (id == null) {
            return;
        }
        NodoArbol<ElementoJerarquia> nodo = sistema.buscarNodo(id);
        if (nodo == null) {
            consola.error("No existe un elemento con identificador " + id + ".");
            return;
        }
        ElementoJerarquia actual = nodo.getDato();
        consola.linea("Valor actual: " + actual);

        String nombre = consola.leerLinea(
                "Nuevo nombre [" + actual.getNombre() + "]: ");
        if (nombre == null) {
            return;
        }
        if (nombre.isBlank()) {
            nombre = actual.getNombre();
        }
        String descripcion = consola.leerLinea(
                "Nueva descripción [" + actual.getDescripcion() + "]: ");
        if (descripcion == null) {
            return;
        }
        if (descripcion.isBlank()) {
            descripcion = actual.getDescripcion();
        }

        if (actual instanceof Vacante vacante) {
            double salario = leerDecimalOpcional(
                    "Nuevo salario", vacante.getSalario());
            if (salario < 0) {
                return;
            }
            String modalidad = leerTextoOpcional(
                    "Nueva modalidad", vacante.getModalidad());
            if (modalidad == null) {
                return;
            }
            int experiencia = leerEnteroOpcional(
                    "Nueva experiencia (años)", vacante.getExperienciaAnios());
            if (experiencia < 0) {
                return;
            }
            sistema.modificarVacante(id, nombre, descripcion, salario,
                    modalidad, experiencia);
        } else {
            sistema.modificarElemento(id, nombre, descripcion);
        }
        consola.exito("Elemento modificado sin alterar sus relaciones.");
        consola.linea("Nuevo valor: " + sistema.buscarElemento(id));
        if (actual instanceof Vacante) {
            consola.linea("La red usa el mismo objeto, así que el cambio ya se refleja allí.");
        }
    }

    private void eliminarElemento() {
        consola.titulo("Eliminar elemento del catálogo");
        String id = consola.leerObligatorio("ID del elemento a eliminar: ");
        if (id == null) {
            return;
        }
        NodoArbol<ElementoJerarquia> nodo = sistema.buscarNodo(id);
        if (nodo == null) {
            consola.error("No existe un elemento con identificador " + id + ".");
            return;
        }
        if (nodo == sistema.getCatalogo().getRaiz()) {
            consola.error("No se puede eliminar la raíz del catálogo.");
            return;
        }
        List<ElementoJerarquia> subarbol = sistema.getCatalogo().subarbol(id);
        long vacantes = subarbol.stream().filter(e -> e instanceof Vacante).count();
        consola.aviso("Se eliminará el nodo y todo su subárbol.");
        consola.linea("Elementos afectados: " + subarbol.size()
                + " | Vacantes que saldrán de la red: " + vacantes);
        for (ElementoJerarquia elemento : subarbol) {
            consola.linea("  - " + elemento);
        }
        if (!consola.confirmar("¿Confirma la eliminación?")) {
            consola.linea("Operación cancelada.");
            return;
        }
        ResultadoEliminacion resultado = sistema.eliminarElemento(id);
        consola.exito("Eliminación completada.");
        consola.linea("Nodos eliminados: " + resultado.getElementosEliminados().size());
        consola.linea("Vacantes retiradas de la red: "
                + resultado.getVacantesRetiradas().size());
        consola.linea("Conexiones retiradas de la red: "
                + resultado.getAristasRetiradas());
        consola.linea("Catálogo actual: " + sistema.getCatalogo().getTamano()
                + " nodos | Red: " + sistema.getRed().getCantidadVertices()
                + " vértices y " + sistema.getRed().getCantidadAristas()
                + " conexiones");
    }

    private void consultarRelacionesArbol() {
        consola.titulo("Consultar relaciones del árbol");
        String id = consola.leerObligatorio("ID del elemento: ");
        if (id == null) {
            return;
        }
        NodoArbol<ElementoJerarquia> nodo = sistema.buscarNodo(id);
        if (nodo == null) {
            consola.error("No existe un elemento con identificador " + id + ".");
            return;
        }
        consola.linea("Elemento: " + nodo.getDato());
        ElementoJerarquia padre = sistema.getCatalogo().padre(id);
        consola.linea("Padre: " + (padre == null ? "(raíz del catálogo)" : padre));
        List<ElementoJerarquia> hijos = sistema.getCatalogo().hijos(id);
        consola.linea("Hijos directos (" + hijos.size() + "): "
                + formatearLista(hijos));
        consola.linea("Nivel (raíz = 0): " + sistema.getCatalogo().nivel(id));
        consola.linea("Altura del subárbol (aristas): "
                + sistema.getCatalogo().altura(id));
        consola.linea("Altura total del árbol (aristas): "
                + sistema.getCatalogo().altura());
        consola.linea("Ruta desde la raíz: "
                + formatearRuta(sistema.getCatalogo().rutaDesdeRaiz(id)));
        consola.linea("¿Es hoja? " + (nodo.esHoja() ? "Sí" : "No"));
    }

    private void recorridosArbol() {
        boolean volver = false;
        while (!volver) {
            consola.titulo("Recorridos del árbol");
            consola.linea("1. Preorden (nodo, luego hijos)");
            consola.linea("2. Postorden (hijos, luego nodo)");
            consola.linea("3. Por niveles (BFS del árbol)");
            consola.linea("0. Volver");
            int opcion = consola.leerEnteroEnRango("Recorrido: ", 0, 3);
            if (opcion <= 0) {
                return;
            }
            List<ArbolGeneral.Visita<ElementoJerarquia>> visitas = switch (opcion) {
                case 1 -> sistema.getCatalogo().recorridoPreorden();
                case 2 -> sistema.getCatalogo().recorridoPostorden();
                case 3 -> sistema.getCatalogo().recorridoPorNiveles();
                default -> throw new IllegalStateException("Recorrido no válido.");
            };
            consola.linea();
            switch (opcion) {
                case 1 -> consola.linea(
                        "Preorden: primero el nodo y después cada hijo de izquierda a derecha.");
                case 2 -> consola.linea(
                        "Postorden: primero los hijos y al final el nodo; la raíz aparece de última.");
                case 3 -> consola.linea(
                        "Por niveles: primero la raíz, luego todos los nodos del nivel 1, después el nivel 2, etc.");
            }
            if (opcion == 3) {
                int nivelActual = -1;
                for (ArbolGeneral.Visita<ElementoJerarquia> visita : visitas) {
                    if (visita.getNivel() != nivelActual) {
                        nivelActual = visita.getNivel();
                        consola.linea();
                        consola.linea("Nivel " + nivelActual + ":");
                    }
                    consola.linea("  - " + visita.getDato());
                }
            } else {
                for (ArbolGeneral.Visita<ElementoJerarquia> visita : visitas) {
                    consola.linea("[nivel " + visita.getNivel() + "] "
                            + visita.getDato());
                }
            }
            consola.linea();
            consola.linea("Total de nodos recorridos: " + visitas.size());
        }
    }

    private void mostrarRed() {
        consola.titulo("Red de talento y adyacencias");
        consola.texto(sistema.resumenRed());
        consola.linea();
        consola.texto(sistema.getRed().representacionAdyacencia());
    }

    private void registrarElementoRed() {
        consola.titulo("Registrar elemento de la red");
        consola.linea("1. Candidato");
        consola.linea("2. Competencia");
        consola.linea("0. Volver");
        int opcion = consola.leerEnteroEnRango("Tipo de vértice: ", 0, 2);
        if (opcion <= 0) {
            return;
        }
        String id = consola.leerObligatorio("ID: ");
        if (id == null) {
            return;
        }
        String nombre = consola.leerObligatorio("Nombre: ");
        if (nombre == null) {
            return;
        }
        if (opcion == 1) {
            String email = consola.leerObligatorio("Correo: ");
            if (email == null) {
                return;
            }
            String ciudad = consola.leerObligatorio("Ciudad: ");
            if (ciudad == null) {
                return;
            }
            int experiencia = consola.leerEnteroEnRango(
                    "Años de experiencia: ", 0, 60);
            if (experiencia < 0) {
                return;
            }
            Candidato candidato = sistema.registrarCandidato(id, nombre,
                    email, ciudad, experiencia);
            consola.exito("Candidato registrado: " + candidato);
        } else {
            String area = consola.leerObligatorio("Área de conocimiento: ");
            if (area == null) {
                return;
            }
            Competencia competencia = sistema.registrarCompetencia(id, nombre, area);
            consola.exito("Competencia registrada: " + competencia);
        }
        consola.linea("Vértice agregado a la red. Aún no tiene conexiones; "
                + "use la opción 10 para relacionarlo.");
    }

    private void crearConexion() {
        consola.titulo("Crear conexión laboral");
        consola.linea("1. DOMINA      candidato -> competencia   (nivel 1-5)");
        consola.linea("2. HABILITA    competencia -> vacante     (nivel 1-5)");
        consola.linea("3. POSTULA     candidato -> vacante");
        consola.linea("4. RECOMIENDA  candidato -> candidato");
        consola.linea("0. Volver");
        int opcion = consola.leerEnteroEnRango("Tipo de relación: ", 0, 4);
        if (opcion <= 0) {
            return;
        }
        TipoRelacion tipo = switch (opcion) {
            case 1 -> TipoRelacion.DOMINA;
            case 2 -> TipoRelacion.HABILITA;
            case 3 -> TipoRelacion.POSTULA;
            case 4 -> TipoRelacion.RECOMIENDA;
            default -> throw new IllegalStateException("Relación no válida.");
        };
        consola.linea("Significado: " + tipo.getDescripcion());
        String origen = consola.leerObligatorio("ID del vértice origen: ");
        if (origen == null) {
            return;
        }
        String destino = consola.leerObligatorio("ID del vértice destino: ");
        if (destino == null) {
            return;
        }
        int nivel = 0;
        if (tipo == TipoRelacion.DOMINA || tipo == TipoRelacion.HABILITA) {
            nivel = consola.leerEnteroEnRango("Nivel (1-5): ", 1, 5);
            if (nivel < 0) {
                return;
            }
        }
        Arista arista = sistema.crearConexion(origen, destino, tipo, nivel);
        consola.exito("Conexión creada: " + origen + " --> " + destino
                + " [" + arista.getDescripcion() + "]");
        consola.linea("Grado de salida de " + origen + ": "
                + sistema.getRed().gradoSalida(origen)
                + " | Grado de entrada de " + destino + ": "
                + sistema.getRed().gradoEntrada(destino));
    }

    private void eliminarConexion() {
        consola.titulo("Eliminar conexión");
        String origen = consola.leerObligatorio("ID del vértice origen: ");
        if (origen == null) {
            return;
        }
        String destino = consola.leerObligatorio("ID del vértice destino: ");
        if (destino == null) {
            return;
        }
        int eliminadas = sistema.eliminarConexion(origen, destino);
        if (eliminadas == 0) {
            consola.aviso("No existía una conexión directa de "
                    + origen + " hacia " + destino + ".");
        } else {
            consola.exito("Conexiones eliminadas: " + eliminadas
                    + " (" + origen + " --> " + destino + ")");
        }
        consola.linea("Grado de salida de " + origen + ": "
                + sistema.getRed().gradoSalida(origen)
                + " | Grado de entrada de " + destino + ": "
                + sistema.getRed().gradoEntrada(destino));
    }

    private void consultarConexiones() {
        consola.titulo("Consultar conexiones y grado");
        String id = consola.leerObligatorio("ID del vértice: ");
        if (id == null) {
            return;
        }
        consola.texto(sistema.describirConexiones(id));
    }

    private void ejecutarBfs() {
        consola.titulo("Recorrido BFS (anchura)");
        String id = consola.leerObligatorio("ID del vértice inicial: ");
        if (id == null) {
            return;
        }
        ResultadoRecorrido resultado = sistema.getRed().bfs(id);
        consola.linea("BFS desde " + formatearVertice(resultado.getOrigen()));
        consola.linea("Estrategia: cola FIFO. Primero se visitan los vértices "
                + "a distancia 1, luego los de distancia 2, y así sucesivamente.");
        Map<Integer, List<Vertice>> porNivel = new TreeMap<>();
        for (Vertice vertice : resultado.getOrden()) {
            int nivel = resultado.getNivel(vertice.getId());
            porNivel.computeIfAbsent(nivel, clave -> new ArrayList<>()).add(vertice);
        }
        for (Map.Entry<Integer, List<Vertice>> entrada : porNivel.entrySet()) {
            consola.linea();
            consola.linea("Nivel " + entrada.getKey()
                    + " (" + entrada.getValue().size() + " vértices):");
            for (Vertice vertice : entrada.getValue()) {
                consola.linea("  - " + formatearVertice(vertice));
            }
        }
        consola.linea();
        consola.linea("Orden completo: " + formatearVertices(resultado.getOrden()));
        consola.linea("Visitados: " + resultado.getCantidadVisitados()
                + " de " + sistema.getRed().getCantidadVertices() + " vértices.");
    }

    private void ejecutarDfs() {
        consola.titulo("Recorrido DFS (profundidad)");
        String id = consola.leerObligatorio("ID del vértice inicial: ");
        if (id == null) {
            return;
        }
        ResultadoRecorrido resultado = sistema.getRed().dfs(id);
        consola.linea("DFS desde " + formatearVertice(resultado.getOrigen()));
        consola.linea("Estrategia: recursión. Se explora una rama hasta el fondo "
                + "antes de retroceder y continuar por otra.");
        consola.linea("Orden de visita (la indentación muestra la profundidad):");
        for (Vertice vertice : resultado.getOrden()) {
            int profundidad = resultado.getNivel(vertice.getId());
            consola.linea("  ".repeat(profundidad) + "- "
                    + formatearVertice(vertice)
                    + " [prof. " + profundidad + "]");
        }
        consola.linea();
        consola.linea("Orden completo: " + formatearVertices(resultado.getOrden()));
        consola.linea("Visitados: " + resultado.getCantidadVisitados()
                + " de " + sistema.getRed().getCantidadVertices() + " vértices.");
    }

    private void buscarRuta() {
        consola.titulo("Buscar ruta más corta");
        String origen = consola.leerObligatorio("ID del vértice origen: ");
        if (origen == null) {
            return;
        }
        String destino = consola.leerObligatorio("ID del vértice destino: ");
        if (destino == null) {
            return;
        }
        ResultadoRecorrido resultado = sistema.getRed().bfs(origen);
        if (!resultado.alcanzado(destino)) {
            consola.aviso("No existe una ruta dirigida desde " + origen
                    + " hasta " + destino + ".");
            consola.linea("Vértices alcanzados desde el origen: "
                    + resultado.getCantidadVisitados() + ".");
            consola.linea("Recuerde que la red es dirigida: una conexión "
                    + "en un sentido no implica la conexión inversa.");
            return;
        }
        List<Vertice> camino = resultado.caminoA(destino);
        List<Arista> aristas = resultado.aristasCaminoA(destino);
        consola.exito("Ruta encontrada con " + aristas.size() + " conexiones.");
        consola.linea("Camino: " + formatearVertices(camino));
        consola.linea();
        consola.linea("Detalle de las conexiones:");
        for (int i = 0; i < aristas.size(); i++) {
            consola.linea("  " + (i + 1) + ". "
                    + formatearVertice(camino.get(i))
                    + " --[" + aristas.get(i).getDescripcion() + "]--> "
                    + formatearVertice(camino.get(i + 1)));
        }
        if (aristas.isEmpty()) {
            consola.linea("El origen y el destino son el mismo vértice.");
        }
        consola.linea();
        consola.linea("La ruta se reconstruyó con los padres guardados por BFS, "
                + "por lo que tiene el mínimo número de aristas.");
    }

    private void calcularCompatibilidad() {
        consola.titulo("Compatibilidad candidato-vacante");
        String id = consola.leerObligatorio("ID de la vacante: ");
        if (id == null) {
            return;
        }
        List<ResultadoCompatibilidad> resultados = sistema.calcularCompatibilidad(id);
        if (resultados.isEmpty()) {
            consola.aviso("No hay candidatos registrados en la red.");
            return;
        }
        consola.linea("Vacante: " + sistema.getRed().exigirVertice(id).getNombre());
        consola.linea("Fórmula: promedio del nivel alcanzado frente al nivel "
                + "exigido en cada competencia; una competencia ausente aporta 0.");
        consola.linea();
        consola.linea(String.format("%-4s %-24s %8s %10s %10s",
                "#", "Candidato", "%", "Cubiertas", "Nivel OK"));
        consola.linea("--------------------------------------------------------------------------");
        int posicion = 1;
        for (ResultadoCompatibilidad resultado : resultados) {
            consola.linea(String.format(Locale.forLanguageTag("es-CO"),
                    "%-4d %-24s %7.1f%% %7d/%-2d %7d/%-2d",
                    posicion++,
                    resultado.getCandidato().getNombre(),
                    resultado.getPorcentaje(),
                    resultado.getCompetenciasPresentes(),
                    resultado.getRequisitos(),
                    resultado.getNivelesCompletos(),
                    resultado.getRequisitos()));
        }
        ResultadoCompatibilidad mejor = resultados.get(0);
        consola.linea();
        consola.linea("Mejor coincidencia: " + mejor.getCandidato().getNombre()
                + " (" + String.format(Locale.forLanguageTag("es-CO"), "%.1f",
                mejor.getPorcentaje()) + "%).");
        if (!mejor.getFaltantes().isEmpty()) {
            consola.linea("Competencias faltantes: " + mejor.getFaltantes());
        }
        if (!mejor.getNivelInsuficiente().isEmpty()) {
            consola.linea("Nivel insuficiente en: " + mejor.getNivelInsuficiente());
        }
        consola.linea("Candidatos evaluados: " + resultados.size() + ".");
    }

    private void detectarCiclos() {
        consola.titulo("Ciclos de recomendación");
        List<List<Vertice>> ciclos = sistema.detectarCiclosRecomendacion();
        if (ciclos.isEmpty()) {
            consola.linea("No se detectaron ciclos de recomendación.");
            return;
        }
        consola.aviso("Se detectaron " + ciclos.size()
                + " ciclo(s) en las relaciones RECOMIENDA.");
        int numero = 1;
        for (List<Vertice> ciclo : ciclos) {
            consola.linea();
            consola.linea("Ciclo " + numero++ + ":");
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < ciclo.size(); i++) {
                if (i > 0) {
                    sb.append(" -> ");
                }
                sb.append(ciclo.get(i).getNombre())
                        .append(" (").append(ciclo.get(i).getId()).append(")");
            }
            consola.linea("  " + sb);
        }
        consola.linea();
        consola.linea("La detección se limita a RECOMIENDA. Los ciclos "
                + "competencia -> vacante -> competencia son estructurales y no "
                + "representan un error de negocio.");
    }

    private void informacionCompleta() {
        consola.titulo("Información completa del sistema");
        consola.texto(sistema.informacionCompleta());
        consola.linea();
        consola.linea("Para ver todas las listas de adyacencia use la opción 8.");
    }

    private String formatearLista(List<ElementoJerarquia> elementos) {
        if (elementos.isEmpty()) {
            return "(ninguno)";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < elementos.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(elementos.get(i).getNombre())
                    .append(" (").append(elementos.get(i).getId()).append(")");
        }
        return sb.toString();
    }

    private String formatearRuta(List<? extends Identificable> elementos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < elementos.size(); i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(elementos.get(i).getNombre())
                    .append(" (").append(elementos.get(i).getId()).append(")");
        }
        return sb.toString();
    }

    private String formatearVertice(Vertice vertice) {
        return "[" + vertice.getTipoVertice().getEtiqueta() + "] "
                + vertice.getNombre() + " (" + vertice.getId() + ")";
    }

    private String formatearVertices(List<Vertice> vertices) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vertices.size(); i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(vertices.get(i).getNombre())
                    .append(" (").append(vertices.get(i).getId()).append(")");
        }
        return sb.toString();
    }

    private double leerDecimalOpcional(String etiqueta, double actual) {
        while (true) {
            String valor = consola.leerLinea(
                    etiqueta + " [" + String.format(Locale.forLanguageTag("es-CO"),
                            "%,.0f", actual) + "]: ");
            if (valor == null) {
                return -1;
            }
            if (valor.isBlank()) {
                return actual;
            }
            try {
                return Double.parseDouble(valor.replace(',', '.'));
            } catch (NumberFormatException ex) {
                consola.error("Ingrese un número válido.");
            }
        }
    }

    private int leerEnteroOpcional(String etiqueta, int actual) {
        while (true) {
            String valor = consola.leerLinea(etiqueta + " [" + actual + "]: ");
            if (valor == null) {
                return -1;
            }
            if (valor.isBlank()) {
                return actual;
            }
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException ex) {
                consola.error("Ingrese un número entero válido.");
            }
        }
    }

    private String leerTextoOpcional(String etiqueta, String actual) {
        String valor = consola.leerLinea(etiqueta + " [" + actual + "]: ");
        if (valor == null) {
            return null;
        }
        return valor.isBlank() ? actual : valor;
    }
}
