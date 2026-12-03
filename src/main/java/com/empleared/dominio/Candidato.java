package com.empleared.dominio;

/**
 * Persona que busca empleo y participa en la red de talento.
 */
public class Candidato extends Elemento implements Vertice {

    private String email;
    private String ciudad;
    private int experienciaAnios;

    public Candidato(String id,
                     String nombre,
                     String email,
                     String ciudad,
                     int experienciaAnios) {
        super(id, nombre);
        setEmail(email);
        setCiudad(ciudad);
        setExperienciaAnios(experienciaAnios);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("El correo no puede estar vacío.");
        }
        this.email = email.trim();
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        if (ciudad == null || ciudad.isBlank()) {
            throw new IllegalArgumentException("La ciudad no puede estar vacía.");
        }
        this.ciudad = ciudad.trim();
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
        return TipoVertice.CANDIDATO;
    }

    @Override
    public String toString() {
        return "[CANDIDATO] " + getNombre() + " (" + getId() + ") | "
                + ciudad + " | " + experienciaAnios + " años";
    }
}
