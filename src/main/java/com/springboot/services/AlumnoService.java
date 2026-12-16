package com.springboot.services;

import com.springboot.dtos.AlumnoPerfilDto;
import com.springboot.dtos.LoginDto;
import com.springboot.dtos.RegistroAlumnoDto;
import com.springboot.entities.Alumno;
import com.springboot.repositories.AlumnoRepository;
import com.springboot.repositories.ClaseRepository;
import com.springboot.utils.DocumentoValidator;
import com.springboot.utils.PersonaUtils;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AlumnoService {

    private final AlumnoRepository alumnoRepository;
    private final ClaseRepository claseRepository;

    public AlumnoService(AlumnoRepository alumnoRepository, ClaseRepository claseRepository) {
        this.alumnoRepository = alumnoRepository;
        this.claseRepository = claseRepository;
    }

    public Map<String, String> registrarAlumno(RegistroAlumnoDto dto) {
        String documentoNormalizado = PersonaUtils.normalizarDocumento(dto.dni());
        String correoNormalizado = PersonaUtils.normalizarCorreo(dto.correo());

        Map<String, String> errores = new LinkedHashMap<>();

        if (!DocumentoValidator.esDocumentoValido(documentoNormalizado)) {
            errores.put("errorDni", "DNI o NIE no válido");
        } else if (alumnoRepository.existsByDni(documentoNormalizado)) {
            errores.put("errorDni", "Ya existe un alumno registrado con ese DNI o NIE");
        }

        if (correoNormalizado.isEmpty()) {
            errores.put("errorCorreo", "El correo electrónico es obligatorio");
        } else if (alumnoRepository.existsByCorreoIgnoreCase(correoNormalizado)) {
            errores.put("errorCorreo", "Ya existe una cuenta registrada con ese correo");
        }

        if (dto.password() == null || dto.password().isBlank()) {
            errores.put("errorPassword", "La contraseña no puede estar vacía");
        }

        if (errores.isEmpty()) {
            Alumno nuevoAlumno = new Alumno(
                    dto.nombre() != null ? dto.nombre().trim() : "",
                    dto.apellido1() != null ? dto.apellido1().trim() : "",
                    dto.apellido2() != null ? dto.apellido2().trim() : "",
                    dto.fecha(),
                    documentoNormalizado,
                    correoNormalizado,
                    dto.password());

            claseRepository.findAll().stream().findFirst().ifPresent(nuevoAlumno::setClase);
            alumnoRepository.save(nuevoAlumno);
        }

        return errores;
    }

    @Transactional(readOnly = true)
    public Optional<Long> autenticar(LoginDto loginDto) {
        String correoLimpio = PersonaUtils.normalizarCorreo(loginDto.correo());
        return alumnoRepository.findByCorreoIgnoreCase(correoLimpio)
                .filter(alumno -> alumno.getPassword().equals(loginDto.password()))
                .map(Alumno::getId);
    }

    @Transactional(readOnly = true)
    public Optional<AlumnoPerfilDto> obtenerPerfilPorId(Long alumnoId) {
        return alumnoRepository.findById(alumnoId)
                .map(alumno -> new AlumnoPerfilDto(
                        alumno.getNombre(),
                        PersonaUtils.formatearNombreCompleto(
                                alumno.getNombre(), alumno.getApellido1(), alumno.getApellido2()),
                        alumno.getDni(),
                        alumno.getFecha(),
                        alumno.getCorreo(),
                        alumno.getCorreoCorporativo()));
    }
}