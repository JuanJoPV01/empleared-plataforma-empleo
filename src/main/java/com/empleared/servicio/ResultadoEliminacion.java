package com.empleared.servicio;

import com.empleared.dominio.ElementoJerarquia;
import com.empleared.dominio.Vacante;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Resultado de eliminar un elemento jerárquico. Permite comprobar el efecto
 * en el árbol y en el grafo, especialmente cuando se elimina un subárbol con
 * varias vacantes.
 */
public class ResultadoEliminacion {

    private final List<ElementoJerarquia> elementosEliminados;
    private final List<Vacante> vacantesRetiradas;
    private final int aristasRetiradas;

    public ResultadoEliminacion(List<ElementoJerarquia> elementosEliminados,
                                List<Vacante> vacantesRetiradas,
                                int aristasRetiradas) {
        this.elementosEliminados = new ArrayList<>(elementosEliminados);
        this.vacantesRetiradas = new ArrayList<>(vacantesRetiradas);
        this.aristasRetiradas = aristasRetiradas;
    }

    public List<ElementoJerarquia> getElementosEliminados() {
        return Collections.unmodifiableList(elementosEliminados);
    }

    public List<Vacante> getVacantesRetiradas() {
        return Collections.unmodifiableList(vacantesRetiradas);
    }

    public int getAristasRetiradas() {
        return aristasRetiradas;
    }
}
