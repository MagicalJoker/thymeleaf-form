package com.springboot.repository;

import com.springboot.model.Curriculum;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para gestionar el {@link Curriculum} de cada alumno.
 */
public interface CurriculumRepository extends JpaRepository<Curriculum, Long> {

    /**
     * Busca el currículum perteneciente al alumno con el id indicado.
     */
    Optional<Curriculum> findByAlumnoId(Long alumnoId);
}
