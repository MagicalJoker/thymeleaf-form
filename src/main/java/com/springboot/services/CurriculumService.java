package com.springboot.services;

import com.springboot.dtos.CurriculumGeneralDto;
import com.springboot.dtos.ExperienciaLaboralDto;
import com.springboot.dtos.IdiomaDto;
import com.springboot.dtos.TitulacionDto;
import com.springboot.entities.Alumno;
import com.springboot.entities.Curriculum;
import com.springboot.entities.ExperienciaLaboral;
import com.springboot.entities.Idioma;
import com.springboot.entities.Titulacion;
import com.springboot.repositories.AlumnoRepository;
import com.springboot.repositories.CurriculumRepository;
import com.springboot.repositories.ExperienciaLaboralRepository;
import com.springboot.repositories.IdiomaRepository;
import com.springboot.repositories.TitulacionRepository;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Capa de servicio para la gestión del {@link Curriculum} y sus elementos asociados
 * (titulaciones, idiomas y experiencias laborales).
 */
@Service
@Transactional
public class CurriculumService {

    private final AlumnoRepository alumnoRepository;
    private final CurriculumRepository curriculumRepository;
    private final TitulacionRepository titulacionRepository;
    private final IdiomaRepository idiomaRepository;
    private final ExperienciaLaboralRepository experienciaLaboralRepository;

    public CurriculumService(
            AlumnoRepository alumnoRepository,
            CurriculumRepository curriculumRepository,
            TitulacionRepository titulacionRepository,
            IdiomaRepository idiomaRepository,
            ExperienciaLaboralRepository experienciaLaboralRepository) {
        this.alumnoRepository = alumnoRepository;
        this.curriculumRepository = curriculumRepository;
        this.titulacionRepository = titulacionRepository;
        this.idiomaRepository = idiomaRepository;
        this.experienciaLaboralRepository = experienciaLaboralRepository;
    }

    /**
     * Obtiene el currículum del alumno indicado o crea uno vacío la primera vez que accede.
     * Inicializa sus colecciones dentro de la transacción para que la vista las renderice sin fallos.
     */
    public Curriculum obtenerOCrearCurriculum(Long alumnoId) {
        Curriculum curriculum = curriculumRepository.findByAlumnoId(alumnoId)
                .orElseGet(() -> {
                    Alumno alumno = alumnoRepository.findById(alumnoId)
                            .orElseThrow(() -> new IllegalArgumentException("Alumno no encontrado: " + alumnoId));
                    return curriculumRepository.save(new Curriculum(alumno));
                });

        // Aseguramos la carga de las listas hijas mientras la sesión JPA está activa
        curriculum.getTitulaciones().size();
        curriculum.getIdiomas().size();
        curriculum.getExperiencias().size();
        return curriculum;
    }

    /**
     * Convierte los datos generales del currículum a {@link CurriculumGeneralDto} para el formulario.
     */
    @Transactional(readOnly = true)
    public CurriculumGeneralDto mapearDatosGenerales(Curriculum curriculum) {
        return new CurriculumGeneralDto(
                curriculum.getSobreMi(),
                curriculum.getAptitudes(),
                curriculum.isCarnetConducir(),
                curriculum.isCochePropio());
    }

    /**
     * Actualiza los campos generales del currículum del alumno.
     */
    public void actualizarDatosGenerales(Long alumnoId, CurriculumGeneralDto dto) {
        Curriculum curriculum = obtenerOCrearCurriculum(alumnoId);
        curriculum.setSobreMi(dto.getSobreMi());
        curriculum.setAptitudes(dto.getAptitudes());
        curriculum.setCarnetConducir(dto.isCarnetConducir());
        curriculum.setCochePropio(dto.isCochePropio());
        curriculumRepository.save(curriculum);
    }

    // =========================================================================
    // ALTAS DE ELEMENTOS DEL CURRÍCULUM
    // =========================================================================

    public Optional<String> agregarTitulacion(Long alumnoId, TitulacionDto dto) {
        if (dto.getNombreTitulo() == null || dto.getNombreTitulo().isBlank()) {
            return Optional.of("El nombre de la titulación es obligatorio.");
        }

        Curriculum curriculum = obtenerOCrearCurriculum(alumnoId);
        Titulacion titulacion = new Titulacion();
        titulacion.setNombreTitulo(dto.getNombreTitulo().trim());
        titulacion.setCentro(dto.getCentro() != null ? dto.getCentro().trim() : null);
        titulacion.setAnioFinalizacion(dto.getAnioFinalizacion());

        curriculum.agregarTitulacion(titulacion);
        titulacionRepository.save(titulacion);
        return Optional.empty();
    }

    public Optional<String> agregarIdioma(Long alumnoId, IdiomaDto dto) {
        if (dto.getNombre() == null || dto.getNombre().isBlank()
                || dto.getNivel() == null || dto.getNivel().isBlank()) {
            return Optional.of("Debes indicar el idioma y su nivel.");
        }

        Curriculum curriculum = obtenerOCrearCurriculum(alumnoId);
        Idioma idioma = new Idioma();
        idioma.setNombre(dto.getNombre().trim());
        idioma.setNivel(dto.getNivel().trim());

        curriculum.agregarIdioma(idioma);
        idiomaRepository.save(idioma);
        return Optional.empty();
    }

    public Optional<String> agregarExperiencia(Long alumnoId, ExperienciaLaboralDto dto) {
        if (dto.getNombreEmpresa() == null || dto.getNombreEmpresa().isBlank()
                || dto.getPuesto() == null || dto.getPuesto().isBlank()
                || dto.getFechaInicio() == null) {
            return Optional.of("Empresa, puesto y fecha de inicio son obligatorios.");
        }

        if (dto.getFechaFin() != null && dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            return Optional.of("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }

        Curriculum curriculum = obtenerOCrearCurriculum(alumnoId);
        ExperienciaLaboral experiencia = new ExperienciaLaboral();
        experiencia.setNombreEmpresa(dto.getNombreEmpresa().trim());
        experiencia.setPuesto(dto.getPuesto().trim());
        experiencia.setFechaInicio(dto.getFechaInicio());
        experiencia.setFechaFin(dto.getFechaFin());
        experiencia.setDescripcion(dto.getDescripcion());

        curriculum.agregarExperiencia(experiencia);
        experienciaLaboralRepository.save(experiencia);
        return Optional.empty();
    }

    // =========================================================================
    // BAJAS CON VERIFICACIÓN DE PERTENENCIA
    // =========================================================================

    public boolean eliminarTitulacion(Long alumnoId, Long titulacionId) {
        return eliminarElementoSiPertenece(
                alumnoId,
                titulacionRepository.findById(titulacionId),
                Titulacion::getCurriculum,
                titulacion -> {
                    titulacion.getCurriculum().getTitulaciones().remove(titulacion);
                    titulacionRepository.delete(titulacion);
                });
    }

    public boolean eliminarIdioma(Long alumnoId, Long idiomaId) {
        return eliminarElementoSiPertenece(
                alumnoId,
                idiomaRepository.findById(idiomaId),
                Idioma::getCurriculum,
                idioma -> {
                    idioma.getCurriculum().getIdiomas().remove(idioma);
                    idiomaRepository.delete(idioma);
                });
    }

    public boolean eliminarExperiencia(Long alumnoId, Long experienciaId) {
        return eliminarElementoSiPertenece(
                alumnoId,
                experienciaLaboralRepository.findById(experienciaId),
                ExperienciaLaboral::getCurriculum,
                experiencia -> {
                    experiencia.getCurriculum().getExperiencias().remove(experiencia);
                    experienciaLaboralRepository.delete(experiencia);
                });
    }

    /**
     * Helper reutilizable que comprueba que el elemento exista y pertenezca al currículum
     * del alumno autenticado antes de borrarlo.
     */
    private <T> boolean eliminarElementoSiPertenece(
            Long alumnoId,
            Optional<T> elementoOpt,
            Function<T, Curriculum> extractorCurriculum,
            Consumer<T> accionEliminar) {

        if (elementoOpt.isEmpty()) {
            return false;
        }

        Curriculum curriculumUsuario = obtenerOCrearCurriculum(alumnoId);
        T elemento = elementoOpt.get();
        Curriculum curriculumElemento = extractorCurriculum.apply(elemento);

        if (curriculumElemento != null && curriculumElemento.getId().equals(curriculumUsuario.getId())) {
            accionEliminar.accept(elemento);
            return true;
        }

        return false;
    }
}
