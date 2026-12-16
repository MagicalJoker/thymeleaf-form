package com.springboot.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Entidad JPA que representa a un alumno registrado en la aplicación.
 * Se mapea contra la tabla "alumnos" de la base de datos local H2.
 */
@Entity
@Table(name = "alumnos")
public class Alumno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido1;

    @Column(nullable = false)
    private String apellido2;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate fecha;

    /**
     * Almacena el DNI o NIE validado en mayúsculas.
     * unique = true impide registrar dos cuentas con el mismo documento.
     */
    @Column(nullable = false, unique = true, length = 9)
    private String dni;

    /**
     * Correo electrónico usado como identificador para iniciar sesión.
     */
    @Column(nullable = false, unique = true)
    private String correo;

    @Column(unique = true)
    private String correoCorporativo;

    /**
     * Contraseña de acceso del alumno (en texto plano por petición didáctica).
     * En producción debe almacenarse siempre cifrada con BCryptPasswordEncoder.
     */
    @Column(nullable = false)
    private String password;

    /**
     * Relación 1 a 1 con el currículum del alumno.
     */
    @OneToOne(mappedBy = "alumno", cascade = CascadeType.ALL, orphanRemoval = true)
    private Curriculum curriculum;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clase_id")
    private Clase clase;

    public Alumno() {
    }

    public Alumno(String nombre, String apellido1, String apellido2, LocalDate fecha, String dni, String correo,
            String password) {
        this.nombre = nombre;
        this.apellido1 = apellido1;
        this.apellido2 = apellido2;
        this.fecha = fecha;
        this.dni = dni;
        this.correo = correo;
        this.password = password;
    }

    @PrePersist
    @PreUpdate
    private void normalizarCamposAntesDeGuardar() {
        if (this.dni != null) {
            this.dni = this.dni.trim().toUpperCase();
        }
        if (this.correo != null) {
            this.correo = this.correo.trim().toLowerCase();
        }
        if (this.correoCorporativo != null) {
            this.correoCorporativo = this.correoCorporativo.trim().toLowerCase();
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

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getCorreoCorporativo() {
        return correoCorporativo;
    }

    public void setCorreoCorporativo(String correoCorporativo) {
        this.correoCorporativo = correoCorporativo;
    }

    public Clase getClase() {
        return clase;
    }

    public void setClase(Clase clase) {
        this.clase = clase;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Curriculum getCurriculum() {
        return curriculum;
    }

    public void setCurriculum(Curriculum curriculum) {
        this.curriculum = curriculum;
    }

    // --- Métodos de dominio ---

    public String getNombreCompleto() {
        return String.format("%s %s %s",
                nombre != null ? nombre : "",
                apellido1 != null ? apellido1 : "",
                apellido2 != null ? apellido2 : "").trim();
    }

    /**
     * Comprueba si el documento propio del alumno es un DNI o NIE válido.
     */
    public boolean tieneDocumentoValido() {
        return esDocumentoValido(this.dni);
    }

    /**
     * Valida de forma estática si una cadena corresponde a un DNI o NIE español válido.
     * Reutilizable desde la capa de servicios antes de construir la entidad.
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

        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        int numero = Integer.parseInt(parteNumerica);
        char letraEsperada = letras.charAt(numero % 23);
        char letraIntroducida = doc.charAt(8);

        return letraEsperada == letraIntroducida;
    }
}
