package com.springboot.repositories;

import com.springboot.entities.Titulacion;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para las titulaciones académicas del currículum.
 */
public interface TitulacionRepository extends JpaRepository<Titulacion, Long> {
}
