package com.springboot.repositories;

import com.springboot.entities.Curriculum;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para gestionar el {@link Curriculum} de cada alumno.
 */
public interface CurriculumRepository extends JpaRepository<Curriculum, Long> {

    Optional<Curriculum> findByAlumnoId(Long alumnoId);
}
