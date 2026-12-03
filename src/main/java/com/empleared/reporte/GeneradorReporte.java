package com.empleared.reporte;

import com.empleared.arbol.ArbolGeneral;
import com.empleared.arbol.NodoArbol;
import com.empleared.dominio.ElementoJerarquia;
import com.empleared.dominio.TipoElemento;
import com.empleared.dominio.TipoRelacion;
import com.empleared.dominio.TipoVertice;
import com.empleared.dominio.Vacante;
import com.empleared.dominio.Vertice;
import com.empleared.grafo.Arista;
import com.empleared.grafo.ConexionEntrante;
import com.empleared.servicio.SistemaEmpleo;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Exporta diagramas SVG y fragmentos HTML construidos a partir de las
 * estructuras reales del sistema.
 *
 * Los diagramas no son dibujos genéricos: se generan recorriendo el árbol y
 * la lista de adyacencia del grafo que se está ejecutando. Por eso el informe
 * y la aplicación siempre coinciden.
 */
public class GeneradorReporte {

    private static final double TREE_MARGIN_X = 28;
    private static final double TREE_TOP = 82;
    private static final double TREE_X_STEP = 245;
    private static final double TREE_ROW = 48;
    private static final double TREE_NODE_W = 220;
    private static final double TREE_NODE_H = 44;

    private static final double GRAPH_NODE_W = 230;
    private static final double GRAPH_NODE_H = 32;
    private static final double GRAPH_ROW = 42;
    private static final double GRAPH_TOP = 92;

    private final SistemaEmpleo sistema;

    public GeneradorReporte(SistemaEmpleo sistema) {
        if (sistema == null) {
            throw new IllegalArgumentException("El sistema es obligatorio.");
        }
        this.sistema = sistema;
    }

    public void exportar(Path directorio) {
        try {
            Files.createDirectories(directorio);
            escribir(directorio.resolve("diagrama-arbol.svg"), generarArbolSvg());
            escribir(directorio.resolve("grafo-candidatos-competencias.svg"),
                    generarVistaCandidatosCompetencias());
            escribir(directorio.resolve("grafo-competencias-vacantes.svg"),
                    generarVistaCompetenciasVacantes());
            escribir(directorio.resolve("grafo-postulaciones.svg"),
                    generarVistaPostulaciones());
            escribir(directorio.resolve("grafo-recomendaciones.svg"),
                    generarVistaRecomendaciones());
            escribir(directorio.resolve("datos-informe.html"), generarDatosHtml());
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudieron exportar los diagramas.", ex);
        }
    }

    private void escribir(Path archivo, String contenido) throws IOException {
        Files.writeString(archivo, contenido, StandardCharsets.UTF_8);
    }

    // ------------------------------------------------------------------
    // Árbol
    // ------------------------------------------------------------------

    private String generarArbolSvg() {
        NodoArbol<ElementoJerarquia> raiz = sistema.getCatalogo().getRaiz();
        Map<String, Punto> posiciones = new LinkedHashMap<>();
        int[] hojas = {0};
        int[] profundidadMaxima = {0};
        layoutArbol(raiz, 0, posiciones, hojas, profundidadMaxima);

        double ancho = TREE_MARGIN_X * 2 + profundidadMaxima[0] * TREE_X_STEP
                + TREE_NODE_W;
        double alto = TREE_TOP + hojas[0] * TREE_ROW + 38;

        StringBuilder sb = new StringBuilder();
        abrirSvg(sb, ancho, alto, "Árbol general del catálogo EmpleaRed");
        sb.append("<rect width=\"").append(f(ancho)).append("\" height=\"")
                .append(f(alto)).append("\" fill=\"#f8fafc\"/>");
        sb.append("<text x=\"").append(f(TREE_MARGIN_X)).append("\" y=\"28\" ")
                .append("font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"20\" ")
                .append("font-weight=\"700\" fill=\"#0f172a\">Árbol general del catálogo EmpleaRed</text>");
        sb.append("<text x=\"").append(f(TREE_MARGIN_X)).append("\" y=\"50\" ")
                .append("font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"12\" ")
                .append("fill=\"#475569\">")
                .append(esc(sistema.getCatalogo().getTamano() + " nodos · altura "
                        + sistema.getCatalogo().altura()
                        + " aristas · " + hojas[0]
                        + " hojas (vacantes) · raíz en nivel 0"))
                .append("</text>");

        for (int nivel = 0; nivel <= profundidadMaxima[0]; nivel++) {
            double x = TREE_MARGIN_X + nivel * TREE_X_STEP;
            sb.append("<text x=\"").append(f(x)).append("\" y=\"72\" ")
                    .append("font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"10\" ")
                    .append("fill=\"#94a3b8\">Nivel ").append(nivel).append("</text>");
        }

        // Aristas primero, para que queden detrás de las cajas.
        for (NodoArbol<ElementoJerarquia> nodo : nodosPreorden(raiz)) {
            Punto origen = posiciones.get(nodo.getDato().getId());
            for (NodoArbol<ElementoJerarquia> hijo : nodo.getHijos()) {
                Punto destino = posiciones.get(hijo.getDato().getId());
                double x1 = origen.x + TREE_NODE_W;
                double y1 = origen.y;
                double x2 = destino.x;
                double y2 = destino.y;
                double control = Math.max(35, (x2 - x1) * 0.55);
                sb.append("<path d=\"M ").append(f(x1)).append(" ").append(f(y1))
                        .append(" C ").append(f(x1 + control)).append(" ").append(f(y1))
                        .append(", ").append(f(x2 - control)).append(" ").append(f(y2))
                        .append(", ").append(f(x2)).append(" ").append(f(y2))
                        .append("\" fill=\"none\" stroke=\"#94a3b8\" stroke-width=\"1.3\"/>");
            }
        }

        for (NodoArbol<ElementoJerarquia> nodo : nodosPreorden(raiz)) {
            Punto punto = posiciones.get(nodo.getDato().getId());
            dibujarNodoArbol(sb, nodo.getDato(), punto.x, punto.y);
        }

        sb.append("<text x=\"").append(f(TREE_MARGIN_X)).append("\" y=\"")
                .append(f(alto - 12)).append("\" ")
                .append("font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"10\" ")
                .append("fill=\"#64748b\">Cada caja muestra el nombre y el identificador. ")
                .append("El color indica el tipo: plataforma, sector, área, cargo o vacante.</text>");
        cerrarSvg(sb);
        return sb.toString();
    }

    private double layoutArbol(NodoArbol<ElementoJerarquia> nodo,
                               int profundidad,
                               Map<String, Punto> posiciones,
                               int[] hojas,
                               int[] profundidadMaxima) {
        profundidadMaxima[0] = Math.max(profundidadMaxima[0], profundidad);
        double y;
        if (nodo.esHoja()) {
            y = TREE_TOP + hojas[0] * TREE_ROW + TREE_ROW / 2.0;
            hojas[0]++;
        } else {
            double suma = 0;
            for (NodoArbol<ElementoJerarquia> hijo : nodo.getHijos()) {
                suma += layoutArbol(hijo, profundidad + 1, posiciones, hojas,
                        profundidadMaxima);
            }
            y = suma / nodo.getHijos().size();
        }
        double x = TREE_MARGIN_X + profundidad * TREE_X_STEP;
        posiciones.put(nodo.getDato().getId(), new Punto(x, y));
        return y;
    }

    private List<NodoArbol<ElementoJerarquia>> nodosPreorden(
            NodoArbol<ElementoJerarquia> raiz) {
        List<NodoArbol<ElementoJerarquia>> nodos = new ArrayList<>();
        recolectarNodos(raiz, nodos);
        return nodos;
    }

    private void recolectarNodos(NodoArbol<ElementoJerarquia> nodo,
                                 List<NodoArbol<ElementoJerarquia>> acumulado) {
        acumulado.add(nodo);
        for (NodoArbol<ElementoJerarquia> hijo : nodo.getHijos()) {
            recolectarNodos(hijo, acumulado);
        }
    }

    private void dibujarNodoArbol(StringBuilder sb,
                                  ElementoJerarquia elemento,
                                  double x,
                                  double y) {
        String color = colorElemento(elemento.getTipo());
        double cajaY = y - TREE_NODE_H / 2.0;
        sb.append("<rect x=\"").append(f(x)).append("\" y=\"").append(f(cajaY))
                .append("\" width=\"").append(f(TREE_NODE_W)).append("\" height=\"")
                .append(f(TREE_NODE_H)).append("\" rx=\"8\" fill=\"").append(color)
                .append("\" stroke=\"#ffffff\" stroke-width=\"1.5\"/>");
        sb.append("<text x=\"").append(f(x + 9)).append("\" y=\"")
                .append(f(y - 3)).append("\" ")
                .append("font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"13\" ")
                .append("font-weight=\"600\" fill=\"#ffffff\">")
                .append(esc(recortar(elemento.getNombre(), 28))).append("</text>");
        sb.append("<text x=\"").append(f(x + 9)).append("\" y=\"")
                .append(f(y + 13)).append("\" ")
                .append("font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"9.5\" ")
                .append("fill=\"rgba(255,255,255,0.86)\">")
                .append(esc(elemento.getId() + " · "
                        + elemento.getTipo().getEtiqueta())).append("</text>");
    }

    private String colorElemento(TipoElemento tipo) {
        return switch (tipo) {
            case PLATAFORMA -> "#1e3a5f";
            case SECTOR -> "#2563eb";
            case AREA -> "#0891b2";
            case CARGO -> "#d97706";
            case VACANTE -> "#15803d";
        };
    }

    // ------------------------------------------------------------------
    // Vistas del grafo
    // ------------------------------------------------------------------

    private String generarVistaCandidatosCompetencias() {
        List<Vertice> candidatos = filtrar(TipoVertice.CANDIDATO);
        List<Vertice> competencias = filtrar(TipoVertice.COMPETENCIA);
        return generarVistaDosColumnas(
                "Red de talento: candidatos y competencias",
                "Aristas DOMINA: el candidato acredita la competencia con un nivel de 1 a 5.",
                candidatos, competencias, Set.of(TipoRelacion.DOMINA),
                "Candidatos", "Competencias");
    }

    private String generarVistaCompetenciasVacantes() {
        List<Vertice> competencias = filtrar(TipoVertice.COMPETENCIA);
        List<Vertice> vacantes = filtrar(TipoVertice.VACANTE);
        return generarVistaDosColumnas(
                "Red de talento: competencias y vacantes",
                "Aristas HABILITA: la competencia es requerida por la vacante con un nivel de 1 a 5.",
                competencias, vacantes, Set.of(TipoRelacion.HABILITA),
                "Competencias", "Vacantes");
    }

    private String generarVistaPostulaciones() {
        List<Vertice> candidatos = filtrar(TipoVertice.CANDIDATO);
        List<Vertice> vacantes = filtrar(TipoVertice.VACANTE);
        return generarVistaDosColumnas(
                "Red de talento: postulaciones",
                "Aristas POSTULA: el candidato presenta su candidatura a una vacante.",
                candidatos, vacantes, Set.of(TipoRelacion.POSTULA),
                "Candidatos", "Vacantes");
    }

    private String generarVistaRecomendaciones() {
        List<Vertice> candidatos = filtrar(TipoVertice.CANDIDATO);
        double ancho = 680;
        double alto = GRAPH_TOP + candidatos.size() * 48 + 55;
        double x = 60;
        Map<String, Punto> posiciones = new LinkedHashMap<>();
        for (int i = 0; i < candidatos.size(); i++) {
            posiciones.put(candidatos.get(i).getId(),
                    new Punto(x, GRAPH_TOP + i * 48 + 24));
        }

        StringBuilder sb = new StringBuilder();
        abrirSvg(sb, ancho, alto, "Recomendaciones entre candidatos");
        sb.append("<rect width=\"").append(f(ancho)).append("\" height=\"")
                .append(f(alto)).append("\" fill=\"#f8fafc\"/>");
        tituloGrafo(sb, "Red de recomendaciones entre candidatos",
                "Aristas RECOMIENDA. Ciclo: CAN-001 → CAN-002 → CAN-003 → "
                        + "CAN-004 → CAN-001 (detectado con DFS).");
        sb.append("<text x=\"").append(f(x)).append("\" y=\"78\" ")
                .append("font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"11\" ")
                .append("fill=\"#475569\">Candidatos (").append(candidatos.size())
                .append(")</text>");

        int indice = 0;
        for (Vertice origen : candidatos) {
            Punto p1 = posiciones.get(origen.getId());
            for (Arista arista : sistema.getRed().aristasSalida(origen.getId())) {
                if (arista.getTipo() != TipoRelacion.RECOMIENDA) {
                    continue;
                }
                Punto p2 = posiciones.get(arista.getDestino().getId());
                if (p1 == null || p2 == null || p1.y == p2.y) {
                    continue;
                }
                double x1 = p1.x + GRAPH_NODE_W;
                double x2 = p2.x + GRAPH_NODE_W;
                double control = 105 + (indice % 3) * 28;
                sb.append("<path d=\"M ").append(f(x1)).append(" ").append(f(p1.y))
                        .append(" C ").append(f(x1 + control)).append(" ").append(f(p1.y))
                        .append(", ").append(f(x2 + control)).append(" ").append(f(p2.y))
                        .append(", ").append(f(x2)).append(" ").append(f(p2.y))
                        .append("\" fill=\"none\" stroke=\"")
                        .append(colorRelacion(arista.getTipo()))
                        .append("\" stroke-width=\"1.8\" opacity=\"0.75\" ")
                        .append("marker-end=\"url(#arrow-recomienda)\"/>");
                indice++;
            }
        }
        for (Vertice vertice : candidatos) {
            Punto punto = posiciones.get(vertice.getId());
            dibujarNodoGrafo(sb, vertice, punto.x, punto.y);
        }
        leyendaGrafo(sb, ancho, alto, List.of(TipoRelacion.RECOMIENDA));
        cerrarSvg(sb);
        return sb.toString();
    }

    private String generarVistaDosColumnas(String titulo,
                                           String subtitulo,
                                           List<Vertice> izquierda,
                                           List<Vertice> derecha,
                                           Set<TipoRelacion> tipos,
                                           String etiquetaIzquierda,
                                           String etiquetaDerecha) {
        double ancho = 820;
        double alto = GRAPH_TOP + Math.max(izquierda.size(), derecha.size())
                * GRAPH_ROW + 58;
        double xIzquierda = 30;
        double xDerecha = ancho - GRAPH_NODE_W - 30;
        Map<String, Punto> posiciones = new LinkedHashMap<>();
        for (int i = 0; i < izquierda.size(); i++) {
            posiciones.put(izquierda.get(i).getId(),
                    new Punto(xIzquierda, GRAPH_TOP + i * GRAPH_ROW + GRAPH_ROW / 2.0));
        }
        for (int i = 0; i < derecha.size(); i++) {
            posiciones.put(derecha.get(i).getId(),
                    new Punto(xDerecha, GRAPH_TOP + i * GRAPH_ROW + GRAPH_ROW / 2.0));
        }

        StringBuilder sb = new StringBuilder();
        abrirSvg(sb, ancho, alto, titulo);
        sb.append("<rect width=\"").append(f(ancho)).append("\" height=\"")
                .append(f(alto)).append("\" fill=\"#f8fafc\"/>");
        tituloGrafo(sb, titulo, subtitulo);
        sb.append("<text x=\"").append(f(xIzquierda)).append("\" y=\"78\" ")
                .append("font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"11\" ")
                .append("font-weight=\"600\" fill=\"#334155\">")
                .append(esc(etiquetaIzquierda + " (" + izquierda.size() + ")"))
                .append("</text>");
        sb.append("<text x=\"").append(f(xDerecha)).append("\" y=\"78\" ")
                .append("font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"11\" ")
                .append("font-weight=\"600\" fill=\"#334155\">")
                .append(esc(etiquetaDerecha + " (" + derecha.size() + ")"))
                .append("</text>");

        for (Vertice origen : izquierda) {
            Punto p1 = posiciones.get(origen.getId());
            for (Arista arista : sistema.getRed().aristasSalida(origen.getId())) {
                if (!tipos.contains(arista.getTipo())) {
                    continue;
                }
                Punto p2 = posiciones.get(arista.getDestino().getId());
                if (p1 == null || p2 == null) {
                    continue;
                }
                double x1 = p1.x + GRAPH_NODE_W;
                double y1 = p1.y;
                double x2 = p2.x;
                double y2 = p2.y;
                double medio = (x1 + x2) / 2.0;
                sb.append("<path d=\"M ").append(f(x1)).append(" ").append(f(y1))
                        .append(" C ").append(f(medio)).append(" ").append(f(y1))
                        .append(", ").append(f(medio)).append(" ").append(f(y2))
                        .append(", ").append(f(x2)).append(" ").append(f(y2))
                        .append("\" fill=\"none\" stroke=\"")
                        .append(colorRelacion(arista.getTipo()))
                        .append("\" stroke-width=\"1.5\" opacity=\"0.62\" ")
                        .append("marker-end=\"url(#arrow-")
                        .append(arista.getTipo().name().toLowerCase())
                        .append(")\"/>");
            }
        }

        for (Vertice vertice : izquierda) {
            Punto punto = posiciones.get(vertice.getId());
            dibujarNodoGrafo(sb, vertice, punto.x, punto.y);
        }
        for (Vertice vertice : derecha) {
            Punto punto = posiciones.get(vertice.getId());
            dibujarNodoGrafo(sb, vertice, punto.x, punto.y);
        }
        leyendaGrafo(sb, ancho, alto, new ArrayList<>(tipos));
        cerrarSvg(sb);
        return sb.toString();
    }

    private List<Vertice> filtrar(TipoVertice tipo) {
        List<Vertice> resultado = new ArrayList<>();
        for (Vertice vertice : sistema.getRed().getVertices()) {
            if (vertice.getTipoVertice() == tipo) {
                resultado.add(vertice);
            }
        }
        return resultado;
    }

    private void tituloGrafo(StringBuilder sb, String titulo, String subtitulo) {
        sb.append("<text x=\"24\" y=\"28\" font-family=\"Segoe UI, Arial, sans-serif\" ")
                .append("font-size=\"19\" font-weight=\"700\" fill=\"#0f172a\">")
                .append(esc(titulo)).append("</text>");
        sb.append("<text x=\"24\" y=\"49\" font-family=\"Segoe UI, Arial, sans-serif\" ")
                .append("font-size=\"11.5\" fill=\"#475569\">")
                .append(esc(subtitulo)).append("</text>");
    }

    private void dibujarNodoGrafo(StringBuilder sb, Vertice vertice, double x, double y) {
        String color = colorVertice(vertice.getTipoVertice());
        double cajaY = y - GRAPH_NODE_H / 2.0;
        sb.append("<rect x=\"").append(f(x)).append("\" y=\"").append(f(cajaY))
                .append("\" width=\"").append(f(GRAPH_NODE_W)).append("\" height=\"")
                .append(f(GRAPH_NODE_H)).append("\" rx=\"7\" fill=\"").append(color)
                .append("\" stroke=\"#ffffff\" stroke-width=\"1.2\"/>");
        sb.append("<text x=\"").append(f(x + 9)).append("\" y=\"")
                .append(f(y - 1)).append("\" ")
                .append("font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"11.5\" ")
                .append("font-weight=\"600\" fill=\"#ffffff\">")
                .append(esc(recortar(vertice.getNombre(), 29))).append("</text>");
        sb.append("<text x=\"").append(f(x + 9)).append("\" y=\"")
                .append(f(y + 11)).append("\" ")
                .append("font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"8.5\" ")
                .append("fill=\"rgba(255,255,255,0.82)\">")
                .append(esc(vertice.getId() + " · "
                        + vertice.getTipoVertice().getEtiqueta())).append("</text>");
    }

    private String colorVertice(TipoVertice tipo) {
        return switch (tipo) {
            case CANDIDATO -> "#7c3aed";
            case COMPETENCIA -> "#0f766e";
            case VACANTE -> "#15803d";
        };
    }

    private String colorRelacion(TipoRelacion tipo) {
        return switch (tipo) {
            case DOMINA -> "#2563eb";
            case HABILITA -> "#16a34a";
            case POSTULA -> "#ea580c";
            case RECOMIENDA -> "#9333ea";
        };
    }

    private void leyendaGrafo(StringBuilder sb, double ancho, double alto,
                              List<TipoRelacion> tipos) {
        double x = 24;
        double y = alto - 20;
        for (TipoRelacion tipo : tipos) {
            sb.append("<line x1=\"").append(f(x)).append("\" y1=\"").append(f(y - 4))
                    .append("\" x2=\"").append(f(x + 26)).append("\" y2=\"")
                    .append(f(y - 4)).append("\" stroke=\"").append(colorRelacion(tipo))
                    .append("\" stroke-width=\"2.4\" marker-end=\"url(#arrow-")
                    .append(tipo.name().toLowerCase()).append(")\"/>");
            sb.append("<text x=\"").append(f(x + 34)).append("\" y=\"").append(f(y))
                    .append("\" font-family=\"Segoe UI, Arial, sans-serif\" font-size=\"10.5\" ")
                    .append("fill=\"#475569\">").append(esc(tipo.getEtiqueta()))
                    .append("</text>");
            x += 150;
        }
    }

    // ------------------------------------------------------------------
    // Utilidades SVG
    // ------------------------------------------------------------------

    private void abrirSvg(StringBuilder sb, double ancho, double alto, String titulo) {
        sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 ")
                .append(f(ancho)).append(" ").append(f(alto))
                .append("\" width=\"").append(f(ancho)).append("\" height=\"")
                .append(f(alto)).append("\" role=\"img\" aria-label=\"")
                .append(esc(titulo)).append("\">");
        sb.append("<defs>");
        for (TipoRelacion tipo : TipoRelacion.values()) {
            sb.append("<marker id=\"arrow-").append(tipo.name().toLowerCase())
                    .append("\" viewBox=\"0 0 10 10\" refX=\"9\" refY=\"5\" ")
                    .append("markerWidth=\"7\" markerHeight=\"7\" orient=\"auto-start-reverse\">")
                    .append("<path d=\"M 0 0 L 10 5 L 0 10 z\" fill=\"")
                    .append(colorRelacion(tipo)).append("\"/>")
                    .append("</marker>");
        }
        sb.append("</defs>");
    }

    private void cerrarSvg(StringBuilder sb) {
        sb.append("</svg>");
    }

    private String f(double valor) {
        return String.format(Locale.ROOT, "%.1f", valor);
    }

    private String recortar(String texto, int maximo) {
        if (texto == null) {
            return "";
        }
        if (texto.length() <= maximo) {
            return texto;
        }
        return texto.substring(0, Math.max(0, maximo - 1)).trim() + "…";
    }

    private String esc(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static class Punto {
        private final double x;
        private final double y;

        Punto(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    // ------------------------------------------------------------------
    // Fragmento HTML para el informe
    // ------------------------------------------------------------------

    private String generarDatosHtml() {
        StringBuilder sb = new StringBuilder();
        sb.append("<section class=\"datos-generados\">");
        sb.append("<h2>Diagramas de las estructuras reales</h2>");
        sb.append("<p>Los diagramas se generaron automáticamente desde el árbol y la lista ")
                .append("de adyacencia de la aplicación. No son imágenes genéricas: cada caja ")
                .append("y cada flecha corresponde a un elemento y a una conexión existente.</p>");

        sb.append(figura("diagrama-arbol.svg",
                "Árbol general del catálogo: 35 nodos, cinco niveles y doce vacantes hoja."));
        sb.append("<h3>El grafo completo en cuatro vistas</h3>");
        sb.append("<p>Para que las conexiones sean legibles, el grafo se presenta por tipo de ")
                .append("relación. La unión de las cuatro vistas contiene los 38 vértices y las ")
                .append("80 aristas de la red.</p>");
        sb.append(figura("grafo-candidatos-competencias.svg",
                "Vista 1. Candidatos y competencias: 35 relaciones DOMINA."));
        sb.append(figura("grafo-competencias-vacantes.svg",
                "Vista 2. Competencias y vacantes: 26 relaciones HABILITA."));
        sb.append(figura("grafo-postulaciones.svg",
                "Vista 3. Postulaciones: 13 relaciones POSTULA."));
        sb.append(figura("grafo-recomendaciones.svg",
                "Vista 4. Recomendaciones: 6 relaciones RECOMIENDA, incluido el ciclo de cuatro candidatos."));

        sb.append("<h3>Resumen de la red</h3>");
        sb.append("<table class=\"tabla\"><thead><tr><th>Indicador</th><th>Valor</th></tr></thead><tbody>");
        sb.append("<tr><td>Vértices</td><td>").append(sistema.getRed().getCantidadVertices())
                .append("</td></tr>");
        sb.append("<tr><td>Aristas</td><td>").append(sistema.getRed().getCantidadAristas())
                .append("</td></tr>");
        for (Map.Entry<TipoVertice, Integer> entrada
                : sistema.getRed().contarVerticesPorTipo().entrySet()) {
            sb.append("<tr><td>Vértices ").append(entrada.getKey().getEtiqueta())
                    .append("</td><td>").append(entrada.getValue()).append("</td></tr>");
        }
        for (Map.Entry<TipoRelacion, Integer> entrada
                : sistema.getRed().contarAristasPorTipo().entrySet()) {
            sb.append("<tr><td>Aristas ").append(entrada.getKey().getEtiqueta())
                    .append("</td><td>").append(entrada.getValue()).append("</td></tr>");
        }
        sb.append("</tbody></table>");

        sb.append("<h3>Vacantes del catálogo</h3>");
        sb.append("<table class=\"tabla\"><thead><tr><th>ID</th><th>Vacante</th>")
                .append("<th>Ruta jerárquica</th><th>Salario</th><th>Modalidad</th>")
                .append("<th>Experiencia</th></tr></thead><tbody>");
        for (Vacante vacante : sistema.getVacantes()) {
            List<String> ruta = new ArrayList<>();
            for (ElementoJerarquia elemento : sistema.getCatalogo().rutaDesdeRaiz(vacante.getId())) {
                ruta.add(elemento.getNombre());
            }
            sb.append("<tr><td>").append(esc(vacante.getId())).append("</td><td>")
                    .append(esc(vacante.getNombre())).append("</td><td>")
                    .append(esc(String.join(" › ", ruta))).append("</td><td>$")
                    .append(String.format(Locale.forLanguageTag("es-CO"), "%,.0f",
                            vacante.getSalario()))
                    .append("</td><td>").append(esc(vacante.getModalidad()))
                    .append("</td><td>").append(vacante.getExperienciaAnios())
                    .append(" años</td></tr>");
        }
        sb.append("</tbody></table>");

        sb.append("<h3>Adyacencia completa</h3>");
        sb.append("<p>Cada fila es un vértice y sus conexiones salientes. Los grados de ")
                .append("entrada y salida permiten comprobar el comportamiento del grafo ")
                .append("dirigido.</p>");
        sb.append("<table class=\"tabla tabla-adyacencia\"><thead><tr><th>Vértice</th>")
                .append("<th>Tipo</th><th>Salida</th><th>Entrada</th><th>Total</th>")
                .append("<th>Conexiones salientes</th></tr></thead><tbody>");
        for (Vertice vertice : sistema.getRed().getVertices()) {
            String id = vertice.getId();
            sb.append("<tr><td><strong>").append(esc(vertice.getNombre()))
                    .append("</strong><br><span class=\"id\">").append(esc(id))
                    .append("</span></td><td>")
                    .append(esc(vertice.getTipoVertice().getEtiqueta()))
                    .append("</td><td>").append(sistema.getRed().gradoSalida(id))
                    .append("</td><td>").append(sistema.getRed().gradoEntrada(id))
                    .append("</td><td>").append(sistema.getRed().gradoTotal(id))
                    .append("</td><td>");
            List<Arista> salientes = sistema.getRed().aristasSalida(id);
            if (salientes.isEmpty()) {
                sb.append("<span class=\"vacio\">Sin conexiones salientes</span>");
            } else {
                sb.append("<ul class=\"conexiones\">");
                for (Arista arista : salientes) {
                    sb.append("<li>").append(esc(arista.getDestino().getNombre()))
                            .append(" (").append(esc(arista.getDestino().getId()))
                            .append(") <span class=\"relacion\">")
                            .append(esc(arista.getDescripcion())).append("</span></li>");
                }
                sb.append("</ul>");
            }
            sb.append("</td></tr>");
        }
        sb.append("</tbody></table>");

        sb.append("<h3>Catálogo en texto</h3>");
        sb.append("<pre class=\"arbol-texto\">")
                .append(esc(sistema.getCatalogo().representacionTexto()))
                .append("</pre>");

        sb.append("<h3>Métricas de integración</h3>");
        sb.append("<table class=\"tabla\"><tbody>");
        sb.append("<tr><td>Nodos del árbol</td><td>")
                .append(sistema.getCatalogo().getTamano()).append("</td></tr>");
        sb.append("<tr><td>Altura del árbol (aristas)</td><td>")
                .append(sistema.getCatalogo().altura()).append("</td></tr>");
        sb.append("<tr><td>Niveles (raíz = 0)</td><td>")
                .append(sistema.getCatalogo().altura() + 1).append("</td></tr>");
        sb.append("<tr><td>Hojas (vacantes)</td><td>")
                .append(sistema.getCatalogo().contarHojas()).append("</td></tr>");
        sb.append("<tr><td>Vértices de la red</td><td>")
                .append(sistema.getRed().getCantidadVertices()).append("</td></tr>");
        sb.append("<tr><td>Aristas de la red</td><td>")
                .append(sistema.getRed().getCantidadAristas()).append("</td></tr>");
        sb.append("<tr><td>Validación de integración</td><td><pre class=\"integracion\">")
                .append(esc(sistema.validarIntegracion())).append("</pre></td></tr>");
        sb.append("</tbody></table>");

        sb.append("</section>");
        return sb.toString();
    }

    private String figura(String archivo, String pie) {
        return "<figure class=\"diagrama\"><img src=\"" + esc(archivo)
                + "\" alt=\"" + esc(pie) + "\"><figcaption>" + esc(pie)
                + "</figcaption></figure>";
    }
}
