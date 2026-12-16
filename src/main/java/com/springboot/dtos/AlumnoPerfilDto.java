package com.springboot.dtos;

import java.time.LocalDate;

/**
 * DTO de salida (solo lectura) para mostrar los datos personales del alumno en perfil.html
 * y tutor-alumno-cv.html sin exponer la entidad JPA ni la contraseña.
 */
public record AlumnoPerfilDto(
        String nombre,
        String nombreCompleto,
        String dni,
        LocalDate fecha,
        String correo,
        String correoCorporativo
) {
}