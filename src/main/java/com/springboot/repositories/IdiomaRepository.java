package com.springboot.repositories;

import com.springboot.entities.Idioma;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para los idiomas del currículum.
 */
public interface IdiomaRepository extends JpaRepository<Idioma, Long> {
}
