package com.springboot.dtos;

/**
 * DTO de entrada para añadir una nueva titulación académica.
 */
public class TitulacionDto {

    private String nombreTitulo;
    private String centro;
    private Integer anioFinalizacion;

    public TitulacionDto() {
    }

    public String getNombreTitulo() {
        return nombreTitulo;
    }

    public void setNombreTitulo(String nombreTitulo) {
        this.nombreTitulo = nombreTitulo;
    }

    public String getCentro() {
        return centro;
    }

    public void setCentro(String centro) {
        this.centro = centro;
    }

    public Integer getAnioFinalizacion() {
        return anioFinalizacion;
    }

    public void setAnioFinalizacion(Integer anioFinalizacion) {
        this.anioFinalizacion = anioFinalizacion;
    }
}
