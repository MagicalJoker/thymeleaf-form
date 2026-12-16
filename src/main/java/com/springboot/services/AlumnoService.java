package com.springboot.services;

import com.springboot.dtos.AlumnoPerfilDto;
import com.springboot.dtos.LoginDto;
import com.springboot.dtos.RegistroAlumnoDto;
import com.springboot.entities.Alumno;
import com.springboot.repositories.AlumnoRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import com.springboot.repositories.ClaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Capa de servicio encargada de la lógica de negocio relacionada con {@link Alumno}:
 * validaciones de registro, autenticación y proyección hacia DTOs de perfil.
 */
@Service
@Transactional
public class AlumnoService {

    private final AlumnoRepository alumnoRepository;
    private final ClaseRepository claseRepository;

    public AlumnoService(AlumnoRepository alumnoRepository, ClaseRepository claseRepository) {
        this.alumnoRepository = alumnoRepository;
        this.claseRepository = claseRepository;
    }

    /**
     * Valida los datos del DTO de registro y guarda un nuevo alumno en H2 si todo es correcto.
     *
     * @param dto datos enviados desde el formulario de registro
     * @return mapa de errores por campo (vacío si el registro se completó correctamente)
     */
    public Map<String, String> registrarAlumno(RegistroAlumnoDto dto) {
        String documentoNormalizado = dto.getDni() != null ? dto.getDni().trim().toUpperCase() : "";
        String correoNormalizado = dto.getCorreo() != null ? dto.getCorreo().trim().toLowerCase() : "";
        dto.setDni(documentoNormalizado);
        dto.setCorreo(correoNormalizado);

        Map<String, String> errores = new LinkedHashMap<>();

        if (!Alumno.esDocumentoValido(documentoNormalizado)) {
            errores.put("errorDni", "DNI o NIE no válido");
        } else if (alumnoRepository.existsByDni(documentoNormalizado)) {
            errores.put("errorDni", "Ya existe un alumno registrado con ese DNI o NIE");
        }

        if (correoNormalizado.isEmpty()) {
            errores.put("errorCorreo", "El correo electrónico es obligatorio");
        } else if (alumnoRepository.existsByCorreoIgnoreCase(correoNormalizado)) {
            errores.put("errorCorreo", "Ya existe una cuenta registrada con ese correo");
        }

        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            errores.put("errorPassword", "La contraseña no puede estar vacía");
        }

        if (errores.isEmpty()) {
            Alumno nuevoAlumno = new Alumno(
                    dto.getNombre(),
                    dto.getApellido1(),
                    dto.getApellido2(),
                    dto.getFecha(),
                    documentoNormalizado,
                    correoNormalizado,
                    dto.getPassword());

            claseRepository.findAll().stream().findFirst().ifPresent(nuevoAlumno::setClase);
            alumnoRepository.save(nuevoAlumno);
        }

        return errores;
    }

    /**
     * Verifica las credenciales de inicio de sesión.
     *
     * @param loginDto correo y contraseña introducidos
     * @return ID del alumno autenticado si las credenciales son válidas
     */
    @Transactional(readOnly = true)
    public Optional<Long> autenticar(LoginDto loginDto) {
        String correoLimpio = loginDto.getCorreo() != null ? loginDto.getCorreo().trim().toLowerCase() : "";
        return alumnoRepository.findByCorreoIgnoreCase(correoLimpio)
                .filter(alumno -> alumno.getPassword().equals(loginDto.getPassword()))
                .map(Alumno::getId);
    }

    /**
     * Obtiene los datos públicos/personales de un alumno convertidos a {@link AlumnoPerfilDto}.
     */
    @Transactional(readOnly = true)
    public Optional<AlumnoPerfilDto> obtenerPerfilPorId(Long alumnoId) {
        return alumnoRepository.findById(alumnoId)
                .map(alumno -> new AlumnoPerfilDto(
                        alumno.getNombreCompleto(),
                        alumno.getDni(),
                        alumno.getFecha(),
                        alumno.getCorreo()));
    }
}
