package com.springboot.dtos;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * DTO de entrada para añadir una experiencia laboral previa.
 */
public record ExperienciaLaboralDto(
        String nombreEmpresa,
        String puesto,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
        String descripcion
) {
    public ExperienciaLaboralDto() {
        this(null, null, null, null, null);
    }
}