package com.springboot.dtos;

/**
 * DTO de entrada para añadir una nueva titulación académica.
 */
public record TitulacionDto(
        String nombreTitulo,
        String centro,
        Integer anioFinalizacion
) {
    public TitulacionDto() {
        this(null, null, null);
    }
}