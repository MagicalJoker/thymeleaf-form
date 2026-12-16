package com.springboot.dtos;

/**
 * DTO de salida con los datos básicos de la clase asignada al tutor.
 */
public record ClaseDto(
        String nombre,
        String cursoAcademico
) {
}