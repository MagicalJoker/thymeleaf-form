package com.springboot.entities;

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
 * Entidad JPA que representa una clase o grupo específico del centro.
 * Tiene un único {@link Tutor} asignado y agrupa a varios {@link Alumno}.
 */
@Entity
@Table(name = "clases")
public class Clase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(nullable = false)
    private String cursoAcademico;

    /**
     * Lado propietario de la relación 1:1 con Tutor.
     * unique = true impide que un tutor tenga asignada más de una clase.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tutor_id", nullable = false, unique = true)
    private Tutor tutor;

    /**
     * Alumnos matriculados en esta clase (ordenados alfabéticamente por apellidos).
     */
    @OneToMany(mappedBy = "clase")
    @OrderBy("apellido1 ASC, apellido2 ASC, nombre ASC")
    private List<Alumno> alumnos = new ArrayList<>();

    public Clase() {
    }

    public Clase(String nombre, String cursoAcademico, Tutor tutor) {
        this.nombre = nombre;
        this.cursoAcademico = cursoAcademico;
        setTutor(tutor);
    }

    // --- Helpers de sincronización bidireccional ---

    public void setTutor(Tutor tutor) {
        this.tutor = tutor;
        if (tutor != null && tutor.getClase() != this) {
            tutor.setClase(this);
        }
    }

    public void agregarAlumno(Alumno alumno) {
        alumno.setClase(this);
        if (!this.alumnos.contains(alumno)) {
            this.alumnos.add(alumno);
        }
    }

    // --- Getters y Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCursoAcademico() {
        return cursoAcademico;
    }

    public void setCursoAcademico(String cursoAcademico) {
        this.cursoAcademico = cursoAcademico;
    }

    public Tutor getTutor() {
        return tutor;
    }

    public List<Alumno> getAlumnos() {
        return alumnos;
    }

    public void setAlumnos(List<Alumno> alumnos) {
        this.alumnos = alumnos;
    }
}