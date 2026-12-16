package com.springboot.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * Entidad JPA que representa a un profesor tutor del centro.
 * Mantiene una relación estricta 1 a 1 con {@link Clase}.
 */
@Entity
@Table(name = "tutores")
public class Tutor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 9)
    private String dni;

    @Column(nullable = false, unique = true)
    private String correoPersonal;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido1;

    @Column(nullable = false)
    private String apellido2;

    @Column(nullable = false, length = 10)
    private String iniciales;

    @Column(nullable = false)
    private String password;

    /**
     * Lado inverso de la relación 1:1 con Clase.
     * Un tutor solo puede dirigir una única clase.
     */
    @OneToOne(mappedBy = "tutor", fetch = FetchType.LAZY)
    private Clase clase;

    public Tutor() {
    }

    public Tutor(String dni, String correoPersonal, String nombre, String apellido1,
                 String apellido2, String iniciales, String password) {
        this.dni = dni;
        this.correoPersonal = correoPersonal;
        this.nombre = nombre;
        this.apellido1 = apellido1;
        this.apellido2 = apellido2;
        this.iniciales = iniciales;
        this.password = password;
    }

    @PrePersist
    @PreUpdate
    private void normalizarCamposAntesDeGuardar() {
        if (this.dni != null) {
            this.dni = this.dni.trim().toUpperCase();
        }
        if (this.correoPersonal != null) {
            this.correoPersonal = this.correoPersonal.trim().toLowerCase();
        }
        if (this.iniciales == null || this.iniciales.isBlank()) {
            this.iniciales = generarIniciales();
        } else {
            this.iniciales = this.iniciales.trim().toUpperCase();
        }
    }

    private String generarIniciales() {
        StringBuilder sb = new StringBuilder();
        if (nombre != null && !nombre.isBlank()) sb.append(nombre.trim().charAt(0));
        if (apellido1 != null && !apellido1.isBlank()) sb.append(apellido1.trim().charAt(0));
        if (apellido2 != null && !apellido2.isBlank()) sb.append(apellido2.trim().charAt(0));
        return sb.toString().toUpperCase();
    }

    public String getNombreCompleto() {
        return String.format("%s %s %s",
                nombre != null ? nombre : "",
                apellido1 != null ? apellido1 : "",
                apellido2 != null ? apellido2 : "").trim();
    }

    public boolean tieneDocumentoValido() {
        return Alumno.esDocumentoValido(this.dni);
    }

    // --- Getters y Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getCorreoPersonal() {
        return correoPersonal;
    }

    public void setCorreoPersonal(String correoPersonal) {
        this.correoPersonal = correoPersonal;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido1() {
        return apellido1;
    }

    public void setApellido1(String apellido1) {
        this.apellido1 = apellido1;
    }

    public String getApellido2() {
        return apellido2;
    }

    public void setApellido2(String apellido2) {
        this.apellido2 = apellido2;
    }

    public String getIniciales() {
        return iniciales;
    }

    public void setIniciales(String iniciales) {
        this.iniciales = iniciales;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Clase getClase() {
        return clase;
    }

    public void setClase(Clase clase) {
        this.clase = clase;
    }
}