package com.springboot.repository;

import com.springboot.model.Alumno;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para la entidad {@link Alumno}.
 * Al extender JpaRepository, Spring genera automáticamente la implementación en tiempo de ejecución
 * con métodos CRUD (save, findById, delete, etc.) y las consultas derivadas por nombre de método.
 */
public interface AlumnoRepository extends JpaRepository<Alumno, Long> {

    /**
     * Busca un alumno por su correo ignorando mayúsculas/minúsculas (usado en el login).
     */
    Optional<Alumno> findByCorreoIgnoreCase(String correo);

    /**
     * Comprueba si ya existe algún alumno registrado con ese correo (evita duplicados al registrar).
     */
    boolean existsByCorreoIgnoreCase(String correo);

    /**
     * Comprueba si ya existe algún alumno registrado con ese DNI o NIE.
     */
    boolean existsByDni(String dni);
}
