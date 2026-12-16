package com.springboot.dtos;

/**
 * DTO de salida con los datos públicos del tutor autenticado.
 */
public record TutorPerfilDto(
        String nombreCompleto,
        String correoPersonal,
        String iniciales
) {
}