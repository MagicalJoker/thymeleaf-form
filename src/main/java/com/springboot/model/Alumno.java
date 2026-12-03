package com.springboot.model;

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

/**
 * Entidad JPA que representa a un alumno registrado en la aplicación.
 * Se mapea contra la tabla "alumnos" de la base de datos local H2.
 */
@Entity
@Table(name = "alumnos")
public class Alumno {

    /**
     * Clave primaria autoincremental generada automáticamente por H2.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido1;

    @Column(nullable = false)
    private String apellido2;

    /**
     * @DateTimeFormat indica a Spring MVC cómo convertir la fecha que llega
     *                 desde el <input type="date"> (formato ISO yyyy-MM-dd) a
     *                 LocalDate.
     */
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
     * unique = true evita correos duplicados en la base de datos.
     */
    @Column(nullable = false, unique = true)
    private String correo;

    /**
     * Contraseña de acceso del alumno.
     * NOTA DIDÁCTICA: Se guarda en texto plano a petición del proyecto para poder
     * inspeccionarla directamente en la consola H2. En una aplicación real en
     * producción
     * debe guardarse siempre cifrada con BCryptPasswordEncoder (hash irreversible).
     */
    @Column(nullable = false)
    private String password;

    /**
     * Relación 1 a 1 con el currículum del alumno.
     * mappedBy = "alumno" indica que la clave foránea (alumno_id) vive en la tabla
     * curriculums.
     * cascade = ALL y orphanRemoval = true garantizan que si se borra un alumno, se
     * borra su CV.
     */
    @OneToOne(mappedBy = "alumno", cascade = CascadeType.ALL, orphanRemoval = true)
    private Curriculum curriculum;

    /**
     * Constructor vacío obligatorio para JPA y para que Spring MVC instancie el
     * formulario.
     */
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

    /**
     * Hook automático de JPA: antes de insertar o actualizar en H2,
     * normaliza el documento en mayúsculas y el correo en minúsculas sin espacios.
     */
    @PrePersist
    @PreUpdate
    private void normalizarCamposAntesDeGuardar() {
        if (this.dni != null) {
            this.dni = this.dni.trim().toUpperCase();
        }
        if (this.correo != null) {
            this.correo = this.correo.trim().toLowerCase();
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

    // --- Métodos de negocio / validación en el Modelo ---

    /**
     * Devuelve el nombre completo del alumno ya formateado para mostrarlo en las vistas.
     */
    public String getNombreCompleto() {
        return String.format("%s %s %s",
                nombre != null ? nombre : "",
                apellido1 != null ? apellido1 : "",
                apellido2 != null ? apellido2 : "").trim();
    }

    /**
     * Valida si el campo {@code dni} corresponde a un DNI o NIE español válido.
     * <p>
     * Reglas oficiales:
     * <ul>
     *   <li>DNI: 8 dígitos + 1 letra de control.</li>
     *   <li>NIE: letra inicial X, Y o Z + 7 dígitos + 1 letra de control.</li>
     * </ul>
     * Para el NIE se sustituye X -> 0, Y -> 1, Z -> 2 y se aplica el mismo módulo 23 que al DNI.
     */
    public boolean tieneDocumentoValido() {
        if (dni == null) {
            return false;
        }

        String doc = dni.trim().toUpperCase();
        String parteNumerica;

        if (doc.matches("^[0-9]{8}[A-Z]$")) {
            // Caso DNI: tomamos directamente los 8 dígitos iniciales
            parteNumerica = doc.substring(0, 8);
        } else if (doc.matches("^[XYZ][0-9]{7}[A-Z]$")) {
            // Caso NIE: reemplazamos la letra inicial (X=0, Y=1, Z=2) para formar 8 dígitos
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

        // Tabla oficial de letras de control ordenada por resto (0..22) al dividir entre 23
        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        int numero = Integer.parseInt(parteNumerica);
        char letraEsperada = letras.charAt(numero % 23);
        char letraIntroducida = doc.charAt(8);

        return letraEsperada == letraIntroducida;
    }
}
