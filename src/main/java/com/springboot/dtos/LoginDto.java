package com.springboot.dtos;

/**
 * DTO de entrada para el formulario de inicio de sesión.
 */
public record LoginDto(
        String correo,
        String password
) {
    public LoginDto() {
        this(null, null);
    }
}