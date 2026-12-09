package com.springboot.repositories;

import com.springboot.entities.ExperienciaLaboral;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para las experiencias laborales previas del currículum.
 */
public interface ExperienciaLaboralRepository extends JpaRepository<ExperienciaLaboral, Long> {
}
