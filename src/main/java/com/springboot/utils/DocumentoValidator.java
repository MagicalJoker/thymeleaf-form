package com.springboot.utils;

/**
 * Utilidad sin estado para validar documentos de identidad españoles (DNI y NIE).
 */
public final class DocumentoValidator {

    private static final String LETRAS_CONTROL = "TRWAGMYFPDXBNJZSQVHLCKE";

    private DocumentoValidator() {
    }

    /**
     * Comprueba si una cadena corresponde a un DNI (8 dígitos + letra) o NIE (X/Y/Z + 7 dígitos + letra) válido.
     */
    public static boolean esDocumentoValido(String documento) {
        if (documento == null) {
            return false;
        }

        String doc = documento.trim().toUpperCase();
        String parteNumerica;

        if (doc.matches("^[0-9]{8}[A-Z]$")) {
            parteNumerica = doc.substring(0, 8);
        } else if (doc.matches("^[XYZ][0-9]{7}[A-Z]$")) {
            char prefijo = switch (doc.charAt(0)) {
                case 'X' -> '0';
                case 'Y' -> '1';
                case 'Z' -> '2';
                default -> throw new IllegalStateException("Prefijo NIE inesperado: " + doc.charAt(0));
            };
            parteNumerica = prefijo + doc.substring(1, 8);
        } else {
            return false;
        }

        int numero = Integer.parseInt(parteNumerica);
        char letraEsperada = LETRAS_CONTROL.charAt(numero % 23);
        char letraIntroducida = doc.charAt(8);

        return letraEsperada == letraIntroducida;
    }
}