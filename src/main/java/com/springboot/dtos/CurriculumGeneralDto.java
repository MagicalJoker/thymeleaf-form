package com.springboot.dtos;

/**
 * DTO para editar y mostrar los campos generales del currículum (sobre mí, aptitudes, carnet y coche).
 */
public record CurriculumGeneralDto(
        String sobreMi,
        String aptitudes,
        boolean carnetConducir,
        boolean cochePropio
) {
    public CurriculumGeneralDto() {
        this(null, null, false, false);
    }
}