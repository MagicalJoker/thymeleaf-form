package com.springboot.dtos;

/**
 * DTO ligero de fila para listar alumnos en la vista paginada del tutor.
 */
public record AlumnoResumenDto(
        Long id,
        String nombre,
        String apellido1,
        String apellido2
) {
}