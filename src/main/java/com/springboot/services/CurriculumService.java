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

    public Curriculum obtenerOCrearCurriculum(Long alumnoId) {
        Curriculum curriculum = curriculumRepository.findByAlumnoId(alumnoId)
                .orElseGet(() -> {
                    Alumno alumno = alumnoRepository.findById(alumnoId)
                            .orElseThrow(() -> new IllegalArgumentException("Alumno no encontrado: " + alumnoId));
                    return curriculumRepository.save(new Curriculum(alumno));
                });

        curriculum.getTitulaciones().size();
        curriculum.getIdiomas().size();
        curriculum.getExperiencias().size();
        return curriculum;
    }

    @Transactional(readOnly = true)
    public CurriculumGeneralDto mapearDatosGenerales(Curriculum curriculum) {
        return new CurriculumGeneralDto(
                curriculum.getSobreMi(),
                curriculum.getAptitudes(),
                curriculum.isCarnetConducir(),
                curriculum.isCochePropio());
    }

    public void actualizarDatosGenerales(Long alumnoId, CurriculumGeneralDto dto) {
        Curriculum curriculum = obtenerOCrearCurriculum(alumnoId);
        boolean tieneCarnet = dto.carnetConducir();

        curriculum.setSobreMi(dto.sobreMi());
        curriculum.setAptitudes(dto.aptitudes());
        curriculum.setCarnetConducir(tieneCarnet);
        curriculum.setCochePropio(tieneCarnet && dto.cochePropio());
        curriculumRepository.save(curriculum);
    }

    public Optional<String> agregarTitulacion(Long alumnoId, TitulacionDto dto) {
        if (dto.nombreTitulo() == null || dto.nombreTitulo().isBlank()) {
            return Optional.of("El nombre de la titulación es obligatorio.");
        }

        Curriculum curriculum = obtenerOCrearCurriculum(alumnoId);
        Titulacion titulacion = new Titulacion();
        titulacion.setNombreTitulo(dto.nombreTitulo().trim());
        titulacion.setCentro(dto.centro() != null ? dto.centro().trim() : null);
        titulacion.setAnioFinalizacion(dto.anioFinalizacion());

        curriculum.agregarTitulacion(titulacion);
        titulacionRepository.save(titulacion);
        return Optional.empty();
    }

    public Optional<String> agregarIdioma(Long alumnoId, IdiomaDto dto) {
        if (dto.nombre() == null || dto.nombre().isBlank()
                || dto.nivel() == null || dto.nivel().isBlank()) {
            return Optional.of("Debes indicar el idioma y su nivel.");
        }

        Curriculum curriculum = obtenerOCrearCurriculum(alumnoId);
        Idioma idioma = new Idioma();
        idioma.setNombre(dto.nombre().trim());
        idioma.setNivel(dto.nivel().trim());

        curriculum.agregarIdioma(idioma);
        idiomaRepository.save(idioma);
        return Optional.empty();
    }

    public Optional<String> agregarExperiencia(Long alumnoId, ExperienciaLaboralDto dto) {
        if (dto.nombreEmpresa() == null || dto.nombreEmpresa().isBlank()
                || dto.puesto() == null || dto.puesto().isBlank()
                || dto.fechaInicio() == null) {
            return Optional.of("Empresa, puesto y fecha de inicio son obligatorios.");
        }

        if (dto.fechaFin() != null && dto.fechaFin().isBefore(dto.fechaInicio())) {
            return Optional.of("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }

        Curriculum curriculum = obtenerOCrearCurriculum(alumnoId);
        ExperienciaLaboral experiencia = new ExperienciaLaboral();
        experiencia.setNombreEmpresa(dto.nombreEmpresa().trim());
        experiencia.setPuesto(dto.puesto().trim());
        experiencia.setFechaInicio(dto.fechaInicio());
        experiencia.setFechaFin(dto.fechaFin());
        experiencia.setDescripcion(dto.descripcion());

        curriculum.agregarExperiencia(experiencia);
        experienciaLaboralRepository.save(experiencia);
        return Optional.empty();
    }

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