package com.empleared.dominio;

import java.util.Locale;

/**
 * Oferta laboral concreta. Es una hoja del catálogo jerárquico y, al mismo
 * tiempo, un vértice de la red de talento.
 *
 * Se usa exactamente el mismo objeto en ambas estructuras. Por eso, si se
 * modifica el nombre de la vacante desde el árbol, la red muestra el cambio.
 */
public class Vacante extends ElementoJerarquia implements Vertice {

    private double salario;
    private String modalidad;
    private int experienciaAnios;

    public Vacante(String id,
                   String nombre,
                   String descripcion,
                   double salario,
                   String modalidad,
                   int experienciaAnios) {
        super(id, nombre, TipoElemento.VACANTE, descripcion);
        setSalario(salario);
        setModalidad(modalidad);
        setExperienciaAnios(experienciaAnios);
    }

    public double getSalario() {
        return salario;
    }

    public void setSalario(double salario) {
        if (salario < 0) {
            throw new IllegalArgumentException("El salario no puede ser negativo.");
        }
        this.salario = salario;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        if (modalidad == null || modalidad.isBlank()) {
            throw new IllegalArgumentException("La modalidad no puede estar vacía.");
        }
        this.modalidad = modalidad.trim();
    }

    public int getExperienciaAnios() {
        return experienciaAnios;
    }

    public void setExperienciaAnios(int experienciaAnios) {
        if (experienciaAnios < 0) {
            throw new IllegalArgumentException("La experiencia no puede ser negativa.");
        }
        this.experienciaAnios = experienciaAnios;
    }

    @Override
    public TipoVertice getTipoVertice() {
        return TipoVertice.VACANTE;
    }

    @Override
    public String toString() {
        return super.toString()
                + " | " + modalidad
                + " | $" + String.format(Locale.forLanguageTag("es-CO"), "%,.0f", salario)
                + " | " + experienciaAnios + " años de experiencia";
    }
}
