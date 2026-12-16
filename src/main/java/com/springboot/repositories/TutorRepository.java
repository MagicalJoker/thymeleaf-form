package com.springboot.repositories;

import com.springboot.entities.Tutor;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TutorRepository extends JpaRepository<Tutor, Long> {

    Optional<Tutor> findByCorreoPersonalIgnoreCase(String correoPersonal);

    boolean existsByCorreoPersonalIgnoreCase(String correoPersonal);

    boolean existsByDni(String dni);
}