package com.springboot.repositories;

import com.springboot.entities.Alumno;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para la entidad {@link Alumno}.
 */
public interface AlumnoRepository extends JpaRepository<Alumno, Long> {

    Optional<Alumno> findByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByDni(String dni);

    Page<Alumno> findByClaseIdOrderByApellido1AscApellido2AscNombreAsc(Long claseId, Pageable pageable);
}

