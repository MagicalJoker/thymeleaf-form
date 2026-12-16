package com.springboot.dtos;

/**
 * DTO de entrada para añadir un nuevo idioma al currículum.
 */
public record IdiomaDto(
        String nombre,
        String nivel
) {
    public IdiomaDto() {
        this(null, null);
    }
}