package com.springboot.repository;

import com.springboot.model.ExperienciaLaboral;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para las experiencias laborales previas del currículum.
 */
public interface ExperienciaLaboralRepository extends JpaRepository<ExperienciaLaboral, Long> {
}
