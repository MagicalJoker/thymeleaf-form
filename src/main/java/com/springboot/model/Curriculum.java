package com.springboot.model;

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
 * Agrupa los campos simples (sobre mí, aptitudes, carnet, coche propio)
 * y las listas de elementos repetibles (titulaciones, idiomas y experiencias laborales).
 */
@Entity
@Table(name = "curriculums")
public class Curriculum {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Lado propietario de la relación 1 a 1 con Alumno.
     * Crea la columna alumno_id (única y obligatoria) en la tabla curriculums.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alumno_id", nullable = false, unique = true)
    private Alumno alumno;

    /**
     * Texto libre introducido en el <textarea> "Sobre mí".
     */
    @Column(length = 2000)
    private String sobreMi;

    /**
     * Lista o descripción de aptitudes del alumno (por ejemplo separadas por comas).
     */
    @Column(length = 1000)
    private String aptitudes;

    /**
     * Indica si el alumno posee carnet de conducir (checkbox).
     */
    private boolean carnetConducir;

    /**
     * Indica si el alumno dispone de coche propio (checkbox).
     */
    private boolean cochePropio;

    /**
     * Relación 1 a muchos con Titulacion.
     * orphanRemoval = true permite que al eliminar un elemento de la lista se borre en H2.
     */
    @OneToMany(mappedBy = "curriculum", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("anioFinalizacion DESC, id ASC")
    private List<Titulacion> titulaciones = new ArrayList<>();

    /**
     * Relación 1 a muchos con Idioma.
     */
    @OneToMany(mappedBy = "curriculum", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Idioma> idiomas = new ArrayList<>();

    /**
     * Relación 1 a muchos con ExperienciaLaboral, ordenada de la más reciente a la más antigua.
     */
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
    }

    public boolean isCochePropio() {
        return cochePropio;
    }

    public void setCochePropio(boolean cochePropio) {
        this.cochePropio = cochePropio;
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

    // --- Helpers para mantener sincronizados ambos lados de la relación JPA ---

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
