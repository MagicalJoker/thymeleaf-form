package com.springboot.utils;

/**
 * Funciones auxiliares para normalización y formateo de datos personales.
 */
public final class PersonaUtils {

    private PersonaUtils() {
    }

    public static String normalizarDocumento(String documento) {
        return documento != null ? documento.trim().toUpperCase() : "";
    }

    public static String normalizarCorreo(String correo) {
        return correo != null ? correo.trim().toLowerCase() : "";
    }

    public static String formatearNombreCompleto(String nombre, String apellido1, String apellido2) {
        return String.format("%s %s %s",
                nombre != null ? nombre.trim() : "",
                apellido1 != null ? apellido1.trim() : "",
                apellido2 != null ? apellido2.trim() : "").trim();
    }

    public static String generarIniciales(String nombre, String apellido1, String apellido2) {
        StringBuilder sb = new StringBuilder();
        if (nombre != null && !nombre.isBlank()) {
            sb.append(nombre.trim().charAt(0));
        }
        if (apellido1 != null && !apellido1.isBlank()) {
            sb.append(apellido1.trim().charAt(0));
        }
        if (apellido2 != null && !apellido2.isBlank()) {
            sb.append(apellido2.trim().charAt(0));
        }
        return sb.toString().toUpperCase();
    }
}