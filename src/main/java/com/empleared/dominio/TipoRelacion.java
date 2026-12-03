package com.empleared.dominio;

/**
 * Relaciones dirigidas que puede representar la red de EmpleaRed.
 *
 * Cada relación tiene un origen y un destino con significado propio:
 * no son conexiones genéricas.
 */
public enum TipoRelacion {

    DOMINA("domina",
            "El candidato acredita una competencia con un nivel de dominio."),
    HABILITA("habilita",
            "La competencia es requerida por la vacante con un nivel exigido."),
    POSTULA("postula",
            "El candidato presenta su candidatura a la vacante."),
    RECOMIENDA("recomienda",
            "Un candidato recomienda a otro candidato de su red de contacto.");

    private final String etiqueta;
    private final String descripcion;

    TipoRelacion(String etiqueta, String descripcion) {
        this.etiqueta = etiqueta;
        this.descripcion = descripcion;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
