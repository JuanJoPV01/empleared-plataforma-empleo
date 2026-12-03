package com.empleared.arbol;

import com.empleared.dominio.Identificable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

/**
 * Árbol general implementado desde cero.
 *
 * Se eligió un árbol general porque un sector puede tener muchas áreas, un
 * área muchas cargos y un cargo muchas vacantes. Limitar la estructura a dos
 * hijos (árbol binario) no representa la realidad del catálogo.
 *
 * Operaciones principales:
 * - insertar un nodo bajo un padre;
 * - buscar por identificador;
 * - consultar hijos, padre, nivel y altura;
 * - eliminar un nodo y todo su subárbol;
 * - recorrer en preorden, postorden y por niveles.
 *
 * @param <T> tipo de dato; debe implementar Identificable.
 */
public class ArbolGeneral<T extends Identificable> {

    private NodoArbol<T> raiz;
    private int tamano;

    public ArbolGeneral() {
        this.raiz = null;
        this.tamano = 0;
    }

    public boolean esVacio() {
        return raiz == null;
    }

    public NodoArbol<T> getRaiz() {
        return raiz;
    }

    public int getTamano() {
        return tamano;
    }

    /**
     * Crea la raíz del árbol. Solo puede existir una raíz.
     */
    public NodoArbol<T> insertarRaiz(T dato) {
        Objects.requireNonNull(dato, "El dato de la raíz es obligatorio.");
        if (raiz != null) {
            throw new IllegalStateException("El árbol ya tiene una raíz.");
        }
        raiz = new NodoArbol<>(dato);
        tamano = 1;
        return raiz;
    }

    /**
     * Inserta un dato como hijo del nodo identificado por idPadre.
     * La ubicación se decide por la relación jerárquica, no por comparación.
     */
    public NodoArbol<T> insertar(String idPadre, T dato) {
        Objects.requireNonNull(dato, "El dato a insertar es obligatorio.");
        if (raiz == null) {
            throw new IllegalStateException("Primero debe existir la raíz del árbol.");
        }
        if (buscar(dato.getId()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un elemento con el identificador " + dato.getId() + ".");
        }
        NodoArbol<T> padre = buscar(idPadre);
        if (padre == null) {
            throw new IllegalArgumentException(
                    "No existe el nodo padre con identificador " + idPadre + ".");
        }
        NodoArbol<T> nuevo = new NodoArbol<>(dato);
        padre.agregarHijo(nuevo);
        tamano++;
        return nuevo;
    }

    /**
     * Búsqueda recursiva por identificador. Recorre el árbol en preorden.
     */
    public NodoArbol<T> buscar(String id) {
        if (id == null || id.isBlank() || raiz == null) {
            return null;
        }
        return buscarEn(raiz, id.trim().toUpperCase());
    }

    private NodoArbol<T> buscarEn(NodoArbol<T> actual, String id) {
        if (actual.getDato().getId().equals(id)) {
            return actual;
        }
        for (NodoArbol<T> hijo : actual.getHijos()) {
            NodoArbol<T> encontrado = buscarEn(hijo, id);
            if (encontrado != null) {
                return encontrado;
            }
        }
        return null;
    }

    public boolean existe(String id) {
        return buscar(id) != null;
    }

    public List<T> hijos(String id) {
        NodoArbol<T> nodo = exigirNodo(id);
        List<T> resultado = new ArrayList<>();
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            resultado.add(hijo.getDato());
        }
        return resultado;
    }

    public T padre(String id) {
        NodoArbol<T> nodo = exigirNodo(id);
        return nodo.getPadre() == null ? null : nodo.getPadre().getDato();
    }

    /**
     * Nivel de un nodo. La raíz está en el nivel 0.
     */
    public int nivel(String id) {
        NodoArbol<T> nodo = exigirNodo(id);
        int nivel = 0;
        NodoArbol<T> actual = nodo;
        while (actual.getPadre() != null) {
            nivel++;
            actual = actual.getPadre();
        }
        return nivel;
    }

    /**
     * Altura del árbol medida en aristas. Un árbol con solo la raíz tiene
     * altura 0; un árbol vacío se reporta como 0.
     */
    public int altura() {
        return raiz == null ? 0 : alturaNodo(raiz);
    }

    /**
     * Altura del subárbol cuya raíz es el nodo indicado, medida en aristas.
     */
    public int altura(String id) {
        return alturaNodo(exigirNodo(id));
    }

    private int alturaNodo(NodoArbol<T> nodo) {
        int maxima = 0;
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            maxima = Math.max(maxima, 1 + alturaNodo(hijo));
        }
        return maxima;
    }

    public int contarHojas() {
        if (raiz == null) {
            return 0;
        }
        return contarHojas(raiz);
    }

    private int contarHojas(NodoArbol<T> nodo) {
        if (nodo.esHoja()) {
            return 1;
        }
        int total = 0;
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            total += contarHojas(hijo);
        }
        return total;
    }

    /**
     * Recorrido en preorden: nodo, luego cada hijo de izquierda a derecha.
     */
    public List<Visita<T>> recorridoPreorden() {
        List<Visita<T>> resultado = new ArrayList<>();
        if (raiz != null) {
            preorden(raiz, 0, resultado);
        }
        return resultado;
    }

    private void preorden(NodoArbol<T> nodo, int nivel, List<Visita<T>> resultado) {
        resultado.add(new Visita<>(nodo.getDato(), nivel));
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            preorden(hijo, nivel + 1, resultado);
        }
    }

    /**
     * Recorrido en postorden: primero los hijos, luego el nodo.
     */
    public List<Visita<T>> recorridoPostorden() {
        List<Visita<T>> resultado = new ArrayList<>();
        if (raiz != null) {
            postorden(raiz, 0, resultado);
        }
        return resultado;
    }

    private void postorden(NodoArbol<T> nodo, int nivel, List<Visita<T>> resultado) {
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            postorden(hijo, nivel + 1, resultado);
        }
        resultado.add(new Visita<>(nodo.getDato(), nivel));
    }

    /**
     * Recorrido por niveles (BFS del árbol). Usa una cola: primero la raíz,
     * luego todos los nodos del nivel 1, después los del nivel 2, etc.
     */
    public List<Visita<T>> recorridoPorNiveles() {
        List<Visita<T>> resultado = new ArrayList<>();
        if (raiz == null) {
            return resultado;
        }
        Queue<NodoArbol<T>> cola = new LinkedList<>();
        Queue<Integer> niveles = new LinkedList<>();
        cola.add(raiz);
        niveles.add(0);
        while (!cola.isEmpty()) {
            NodoArbol<T> actual = cola.poll();
            int nivel = niveles.poll();
            resultado.add(new Visita<>(actual.getDato(), nivel));
            for (NodoArbol<T> hijo : actual.getHijos()) {
                cola.add(hijo);
                niveles.add(nivel + 1);
            }
        }
        return resultado;
    }

    /**
     * Devuelve todos los datos del subárbol cuya raíz es el nodo indicado,
     * en preorden. Se usa para conocer el impacto de una eliminación antes de
     * ejecutarla y para retirar del grafo las vacantes que dependen del nodo.
     */
    public List<T> subarbol(String id) {
        NodoArbol<T> nodo = exigirNodo(id);
        List<T> datos = new ArrayList<>();
        recolectar(nodo, datos);
        return datos;
    }

    /**
     * Ruta desde la raíz hasta el nodo indicado, incluidos ambos extremos.
     */
    public List<T> rutaDesdeRaiz(String id) {
        NodoArbol<T> nodo = exigirNodo(id);
        Deque<T> ruta = new ArrayDeque<>();
        NodoArbol<T> actual = nodo;
        while (actual != null) {
            ruta.addFirst(actual.getDato());
            actual = actual.getPadre();
        }
        return new ArrayList<>(ruta);
    }

    /**
     * Elimina el nodo y todo su subárbol. La política es explícita: no se
     * reubican los hijos, porque un área sin su sector o una vacante sin su
     * cargo perdería el contexto que le da sentido al catálogo.
     *
     * @return los datos eliminados, en preorden, incluido el nodo raíz del
     *         subárbol.
     */
    public List<T> eliminar(String id) {
        NodoArbol<T> nodo = exigirNodo(id);
        if (nodo == raiz) {
            throw new IllegalArgumentException("No se puede eliminar la raíz del catálogo.");
        }
        NodoArbol<T> padre = nodo.getPadre();
        padre.quitarHijo(nodo);
        List<T> eliminados = new ArrayList<>();
        recolectar(nodo, eliminados);
        tamano -= eliminados.size();
        return eliminados;
    }

    private void recolectar(NodoArbol<T> nodo, List<T> acumulado) {
        acumulado.add(nodo.getDato());
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            recolectar(hijo, acumulado);
        }
    }

    private NodoArbol<T> exigirNodo(String id) {
        NodoArbol<T> nodo = buscar(id);
        if (nodo == null) {
            throw new IllegalArgumentException(
                    "No existe un elemento con identificador " + id + ".");
        }
        return nodo;
    }

    /**
     * Representación textual con conectores. Es una vista del árbol real,
     * no una lista de nombres suelta.
     */
    public String representacionTexto() {
        if (raiz == null) {
            return "(catálogo vacío)";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(raiz.getDato()).append(System.lineSeparator());
        List<NodoArbol<T>> hijos = raiz.getHijos();
        for (int i = 0; i < hijos.size(); i++) {
            representarHijo(hijos.get(i), "", i == hijos.size() - 1, sb);
        }
        return sb.toString();
    }

    private void representarHijo(NodoArbol<T> nodo,
                                 String prefijo,
                                 boolean ultimo,
                                 StringBuilder sb) {
        sb.append(prefijo)
                .append(ultimo ? "`-- " : "|-- ")
                .append(nodo.getDato())
                .append(System.lineSeparator());
        String nuevoPrefijo = prefijo + (ultimo ? "    " : "|   ");
        List<NodoArbol<T>> hijos = nodo.getHijos();
        for (int i = 0; i < hijos.size(); i++) {
            representarHijo(hijos.get(i), nuevoPrefijo, i == hijos.size() - 1, sb);
        }
    }

    /**
     * Una visita del recorrido: dato y nivel dentro del árbol.
     */
    public static class Visita<T> {

        private final T dato;
        private final int nivel;

        public Visita(T dato, int nivel) {
            this.dato = dato;
            this.nivel = nivel;
        }

        public T getDato() {
            return dato;
        }

        public int getNivel() {
            return nivel;
        }
    }
}
