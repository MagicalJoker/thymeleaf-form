package com.springboot.dtos;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * DTO de entrada para el formulario de registro de un alumno.
 * Evita enlazar directamente la entidad JPA {@code Alumno} con los parámetros HTTP.
 */
public record RegistroAlumnoDto(
        String nombre,
        String apellido1,
        String apellido2,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
        String dni,
        String correo,
        String password
) {
    public RegistroAlumnoDto() {
        this(null, null, null, null, null, null, null);
    }
}