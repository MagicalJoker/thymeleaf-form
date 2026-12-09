package com.springboot.dtos;

/**
 * DTO para editar y mostrar los campos generales del currículum (sobre mí, aptitudes, carnet y coche).
 */
public class CurriculumGeneralDto {

    private String sobreMi;
    private String aptitudes;
    private boolean carnetConducir;
    private boolean cochePropio;

    public CurriculumGeneralDto() {
    }

    public CurriculumGeneralDto(String sobreMi, String aptitudes, boolean carnetConducir, boolean cochePropio) {
        this.sobreMi = sobreMi;
        this.aptitudes = aptitudes;
        this.carnetConducir = carnetConducir;
        this.cochePropio = cochePropio;
    }

    public String getSobreMi() {
        return sobreMi;
    }

    public void setSobreMi(String sobreMi) {
        this.sobreMi = sobreMi;
    }

    public String getAptitudes() {
        return aptitudes;
    }

    public void setAptitudes(String aptitudes) {
        this.aptitudes = aptitudes;
    }

    public boolean isCarnetConducir() {
        return carnetConducir;
    }

    public void setCarnetConducir(boolean carnetConducir) {
        this.carnetConducir = carnetConducir;
    }

    public boolean isCochePropio() {
        return cochePropio;
    }

    public void setCochePropio(boolean cochePropio) {
        this.cochePropio = cochePropio;
    }
}
