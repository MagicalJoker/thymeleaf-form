package com.springboot.services;

import com.springboot.dtos.AlumnoPerfilDto;
import com.springboot.dtos.AlumnoResumenDto;
import com.springboot.dtos.ClaseDto;
import com.springboot.dtos.LoginDto;
import com.springboot.dtos.TutorPerfilDto;
import com.springboot.entities.Tutor;
import com.springboot.repositories.AlumnoRepository;
import com.springboot.repositories.ClaseRepository;
import com.springboot.repositories.TutorRepository;
import com.springboot.utils.PersonaUtils;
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
        String correoLimpio = PersonaUtils.normalizarCorreo(loginDto.correo());
        return tutorRepository.findByCorreoPersonalIgnoreCase(correoLimpio)
                .filter(tutor -> tutor.getPassword().equals(loginDto.password()))
                .map(Tutor::getId);
    }

    public Optional<TutorPerfilDto> obtenerPerfilPorId(Long tutorId) {
        return tutorRepository.findById(tutorId)
                .map(tutor -> {
                    String iniciales = (tutor.getIniciales() == null || tutor.getIniciales().isBlank())
                            ? PersonaUtils.generarIniciales(tutor.getNombre(), tutor.getApellido1(), tutor.getApellido2())
                            : tutor.getIniciales().trim().toUpperCase();
                    return new TutorPerfilDto(
                            PersonaUtils.formatearNombreCompleto(
                                    tutor.getNombre(), tutor.getApellido1(), tutor.getApellido2()),
                            tutor.getCorreoPersonal(),
                            iniciales);
                });
    }

    public Optional<ClaseDto> obtenerClaseDeTutor(Long tutorId) {
        return claseRepository.findByTutorId(tutorId)
                .map(clase -> new ClaseDto(clase.getNombre(), clase.getCursoAcademico()));
    }

    public Page<AlumnoResumenDto> listarAlumnosPaginados(Long tutorId, int page, int size) {
        int paginaSegura = Math.max(0, page);
        return claseRepository.findByTutorId(tutorId)
                .map(clase -> alumnoRepository
                        .findByClaseIdOrderByApellido1AscApellido2AscNombreAsc(
                                clase.getId(),
                                PageRequest.of(paginaSegura, size))
                        .map(al -> new AlumnoResumenDto(
                                al.getId(),
                                al.getNombre(),
                                al.getApellido1(),
                                al.getApellido2())))
                .orElseGet(() -> Page.empty(PageRequest.of(paginaSegura, size)));
    }

    /**
     * Devuelve el perfil del alumno solo si pertenece a la clase dirigida por el tutor autenticado.
     */
    public Optional<AlumnoPerfilDto> obtenerAlumnoDeTutor(Long tutorId, Long alumnoId) {
        return claseRepository.findByTutorId(tutorId)
                .flatMap(clase -> alumnoRepository.findById(alumnoId)
                        .filter(alumno -> alumno.getClase() != null
                                && alumno.getClase().getId().equals(clase.getId()))
                        .map(alumno -> new AlumnoPerfilDto(
                                alumno.getNombre(),
                                PersonaUtils.formatearNombreCompleto(
                                        alumno.getNombre(), alumno.getApellido1(), alumno.getApellido2()),
                                alumno.getDni(),
                                alumno.getFecha(),
                                alumno.getCorreo(),
                                alumno.getCorreoCorporativo())));
    }
}