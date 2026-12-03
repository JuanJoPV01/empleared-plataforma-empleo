package com.empleared.dominio;

/**
 * Tipos de vértice de la red de talento.
 *
 * La red es heterogénea: relaciona candidatos, competencias y vacantes.
 */
public enum TipoVertice {

    CANDIDATO("Candidato"),
    COMPETENCIA("Competencia"),
    VACANTE("Vacante");

    private final String etiqueta;

    TipoVertice(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
