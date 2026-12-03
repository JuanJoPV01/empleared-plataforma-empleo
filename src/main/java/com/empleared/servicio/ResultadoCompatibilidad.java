package com.empleared.servicio;

import com.empleared.dominio.Candidato;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Resultado del cálculo de afinidad entre un candidato y una vacante.
 *
 * El porcentaje combina el nivel de dominio del candidato con el nivel
 * exigido por cada competencia. Una competencia faltante aporta cero.
 */
public class ResultadoCompatibilidad {

    private final Candidato candidato;
    private final double porcentaje;
    private final int requisitos;
    private final int competenciasPresentes;
    private final int nivelesCompletos;
    private final List<String> faltantes;
    private final List<String> nivelInsuficiente;

    public ResultadoCompatibilidad(Candidato candidato,
                                   double porcentaje,
                                   int requisitos,
                                   int competenciasPresentes,
                                   int nivelesCompletos,
                                   List<String> faltantes,
                                   List<String> nivelInsuficiente) {
        this.candidato = candidato;
        this.porcentaje = porcentaje;
        this.requisitos = requisitos;
        this.competenciasPresentes = competenciasPresentes;
        this.nivelesCompletos = nivelesCompletos;
        this.faltantes = new ArrayList<>(faltantes);
        this.nivelInsuficiente = new ArrayList<>(nivelInsuficiente);
    }

    public Candidato getCandidato() {
        return candidato;
    }

    public double getPorcentaje() {
        return porcentaje;
    }

    public int getRequisitos() {
        return requisitos;
    }

    public int getCompetenciasPresentes() {
        return competenciasPresentes;
    }

    public int getNivelesCompletos() {
        return nivelesCompletos;
    }

    public List<String> getFaltantes() {
        return Collections.unmodifiableList(faltantes);
    }

    public List<String> getNivelInsuficiente() {
        return Collections.unmodifiableList(nivelInsuficiente);
    }
}
