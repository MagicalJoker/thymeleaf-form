package com.springboot.dtos;

/**
 * DTO de entrada para añadir un nuevo idioma al currículum.
 */
public class IdiomaDto {

    private String nombre;
    private String nivel;

    public IdiomaDto() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = nivel;
    }
}
