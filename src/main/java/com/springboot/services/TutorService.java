package com.springboot.services;

import com.springboot.dtos.LoginDto;
import com.springboot.entities.Alumno;
import com.springboot.entities.Clase;
import com.springboot.entities.Tutor;
import com.springboot.repositories.AlumnoRepository;
import com.springboot.repositories.ClaseRepository;
import com.springboot.repositories.TutorRepository;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TutorService {

    private final TutorRepository tutorRepository;
    private final ClaseRepository claseRepository;
    private final AlumnoRepository alumnoRepository;

    public TutorService(TutorRepository tutorRepository,
                        ClaseRepository claseRepository,
                        AlumnoRepository alumnoRepository) {
        this.tutorRepository = tutorRepository;
        this.claseRepository = claseRepository;
        this.alumnoRepository = alumnoRepository;
    }

    public Optional<Long> autenticar(LoginDto loginDto) {
        String correoLimpio = loginDto.getCorreo() != null ? loginDto.getCorreo().trim().toLowerCase() : "";
        return tutorRepository.findByCorreoPersonalIgnoreCase(correoLimpio)
                .filter(tutor -> tutor.getPassword().equals(loginDto.getPassword()))
                .map(Tutor::getId);
    }

    public Optional<Tutor> obtenerPorId(Long tutorId) {
        return tutorRepository.findById(tutorId);
    }

    public Optional<Clase> obtenerClaseDeTutor(Long tutorId) {
        return claseRepository.findByTutorId(tutorId);
    }

    public Page<Alumno> listarAlumnosPaginados(Long tutorId, int page, int size) {
        Clase clase = claseRepository.findByTutorId(tutorId)
                .orElseThrow(() -> new IllegalStateException("El tutor no tiene ninguna clase asignada."));
        int paginaSegura = Math.max(0, page);
        return alumnoRepository.findByClaseIdOrderByApellido1AscApellido2AscNombreAsc(
                clase.getId(),
                PageRequest.of(paginaSegura, size)
        );
    }

    /**
     * Devuelve el alumno solo si pertenece a la clase dirigida por el tutor autenticado.
     */
    public Optional<Alumno> obtenerAlumnoDeTutor(Long tutorId, Long alumnoId) {
        return claseRepository.findByTutorId(tutorId)
                .flatMap(clase -> alumnoRepository.findById(alumnoId)
                        .filter(alumno -> alumno.getClase() != null
                                && alumno.getClase().getId().equals(clase.getId())));
    }
}