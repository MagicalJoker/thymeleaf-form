package com.springboot.dtos;

/**
 * DTO de entrada para el formulario de inicio de sesión.
 */
public class LoginDto {

    private String correo;
    private String password;

    public LoginDto() {
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
