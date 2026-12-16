package com.springboot.repositories;

import com.springboot.entities.Clase;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaseRepository extends JpaRepository<Clase, Long> {

    Optional<Clase> findByTutorId(Long tutorId);

    Optional<Clase> findByNombreIgnoreCase(String nombre);
}