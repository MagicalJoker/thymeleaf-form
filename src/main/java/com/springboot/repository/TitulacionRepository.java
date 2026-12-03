package com.springboot.repository;

import com.springboot.model.Titulacion;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para las titulaciones académicas del currículum.
 */
public interface TitulacionRepository extends JpaRepository<Titulacion, Long> {
}
