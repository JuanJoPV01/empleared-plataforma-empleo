package com.empleared.dominio;

/**
 * Competencia o habilidad que puede dominar un candidato y requerir una
 * vacante. Es un vértice compartido por ambos tipos de relación.
 */
public class Competencia extends Elemento implements Vertice {

    private String areaConocimiento;

    public Competencia(String id, String nombre, String areaConocimiento) {
        super(id, nombre);
        setAreaConocimiento(areaConocimiento);
    }

    public String getAreaConocimiento() {
        return areaConocimiento;
    }

    public void setAreaConocimiento(String areaConocimiento) {
        if (areaConocimiento == null || areaConocimiento.isBlank()) {
            throw new IllegalArgumentException("El área de conocimiento no puede estar vacía.");
        }
        this.areaConocimiento = areaConocimiento.trim();
    }

    @Override
    public TipoVertice getTipoVertice() {
        return TipoVertice.COMPETENCIA;
    }

    @Override
    public String toString() {
        return "[COMPETENCIA] " + getNombre() + " (" + getId() + ") | "
                + areaConocimiento;
    }
}
