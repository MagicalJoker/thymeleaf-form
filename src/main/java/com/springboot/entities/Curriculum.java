package com.springboot.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA que almacena el currículum de un {@link Alumno}.
 */
@Entity
@Table(name = "curriculums")
public class Curriculum {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alumno_id", nullable = false, unique = true)
    private Alumno alumno;

    @Column(length = 2000)
    private String sobreMi;

    @Column(length = 1000)
    private String aptitudes;

    private boolean carnetConducir;

    private boolean cochePropio;

    @OneToMany(mappedBy = "curriculum", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("anioFinalizacion DESC, id ASC")
    private List<Titulacion> titulaciones = new ArrayList<>();

    @OneToMany(mappedBy = "curriculum", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Idioma> idiomas = new ArrayList<>();

    @OneToMany(mappedBy = "curriculum", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fechaInicio DESC, id ASC")
    private List<ExperienciaLaboral> experiencias = new ArrayList<>();

    public Curriculum() {
    }

    public Curriculum(Alumno alumno) {
        this.alumno = alumno;
    }

    // --- Getters y Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Alumno getAlumno() {
        return alumno;
    }

    public void setAlumno(Alumno alumno) {
        this.alumno = alumno;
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
        if (!carnetConducir) {
            this.cochePropio = false;
        }
    }

    public boolean isCochePropio() {
        return cochePropio;
    }

    public void setCochePropio(boolean cochePropio) {
        this.cochePropio = this.carnetConducir && cochePropio;
    }

    public List<Titulacion> getTitulaciones() {
        return titulaciones;
    }

    public void setTitulaciones(List<Titulacion> titulaciones) {
        this.titulaciones = titulaciones;
    }

    public List<Idioma> getIdiomas() {
        return idiomas;
    }

    public void setIdiomas(List<Idioma> idiomas) {
        this.idiomas = idiomas;
    }

    public List<ExperienciaLaboral> getExperiencias() {
        return experiencias;
    }

    public void setExperiencias(List<ExperienciaLaboral> experiencias) {
        this.experiencias = experiencias;
    }

    // --- Helpers para mantener sincronizados ambos lados de las relaciones JPA ---

    public void agregarTitulacion(Titulacion titulacion) {
        titulacion.setCurriculum(this);
        this.titulaciones.add(titulacion);
    }

    public void agregarIdioma(Idioma idioma) {
        idioma.setCurriculum(this);
        this.idiomas.add(idioma);
    }

    public void agregarExperiencia(ExperienciaLaboral experiencia) {
        experiencia.setCurriculum(this);
        this.experiencias.add(experiencia);
    }
}
