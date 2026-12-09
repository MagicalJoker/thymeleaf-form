package com.springboot.dtos;

import java.time.LocalDate;

/**
 * DTO de salida (solo lectura) para mostrar los datos personales del alumno en perfil.html
 * sin exponer campos sensibles de la entidad como {@code password} o el {@code id} interno.
 */
public class AlumnoPerfilDto {

    private String nombreCompleto;
    private String dni;
    private LocalDate fecha;
    private String correo;

    public AlumnoPerfilDto() {
    }

    public AlumnoPerfilDto(String nombreCompleto, String dni, LocalDate fecha, String correo) {
        this.nombreCompleto = nombreCompleto;
        this.dni = dni;
        this.fecha = fecha;
        this.correo = correo;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
}
