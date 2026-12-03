package com.springboot.repository;

import com.springboot.model.Idioma;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para los idiomas del currículum.
 */
public interface IdiomaRepository extends JpaRepository<Idioma, Long> {
}
