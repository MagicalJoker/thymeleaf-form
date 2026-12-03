package com.springboot.controller;

import com.springboot.model.Alumno;
import com.springboot.model.Curriculum;
import com.springboot.model.ExperienciaLaboral;
import com.springboot.model.Idioma;
import com.springboot.model.Titulacion;
import com.springboot.repository.AlumnoRepository;
import com.springboot.repository.CurriculumRepository;
import com.springboot.repository.ExperienciaLaboralRepository;
import com.springboot.repository.IdiomaRepository;
import com.springboot.repository.TitulacionRepository;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC para la vista privada de perfil y currículum del alumno (/perfil).
 * Reemplaza al antiguo okController. Todas sus rutas comprueban primero
 * que exista un alumno autenticado en HttpSession.
 */
@Controller
@RequestMapping("/perfil")
public class PerfilController {

    private final AlumnoRepository alumnoRepository;
    private final CurriculumRepository curriculumRepository;
    private final TitulacionRepository titulacionRepository;
    private final IdiomaRepository idiomaRepository;
    private final ExperienciaLaboralRepository experienciaLaboralRepository;

    public PerfilController(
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

    // =========================================================================
    // VISTA PRINCIPAL DE PERFIL Y CURRÍCULUM
    // =========================================================================

    /**
     * Muestra los datos personales del alumno (solo lectura) y todos los bloques
     * editables de su currículum (GET /perfil).
     */
    @GetMapping
    @Transactional
    public String mostrarPerfil(HttpSession session, Model model) {
        Optional<Alumno> alumnoOpt = obtenerAlumnoEnSesion(session);
        if (alumnoOpt.isEmpty()) {
            // Si no hay sesión válida, protegemos la ruta redirigiendo al login
            return "redirect:/login";
        }

        Alumno alumno = alumnoOpt.get();
        Curriculum curriculum = obtenerOCrearCurriculum(alumno);

        // Pasamos el alumno, su currículum actual y objetos vacíos para cada mini-formulario
        model.addAttribute("alumno", alumno);
        model.addAttribute("curriculum", curriculum);
        model.addAttribute("nuevaTitulacion", new Titulacion());
        model.addAttribute("nuevoIdioma", new Idioma());
        model.addAttribute("nuevaExperiencia", new ExperienciaLaboral());

        return "perfil";
    }

    // =========================================================================
    // DATOS GENERALES DEL CURRÍCULUM (Sobre mí, aptitudes, carnet, coche)
    // =========================================================================

    /**
     * Guarda los campos generales del currículum (POST /perfil/curriculum).
     */
    @PostMapping("/curriculum")
    @Transactional
    public String guardarDatosGenerales(
            @ModelAttribute("curriculum") Curriculum datosFormulario,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Optional<Alumno> alumnoOpt = obtenerAlumnoEnSesion(session);
        if (alumnoOpt.isEmpty()) {
            return "redirect:/login";
        }

        // Recuperamos siempre el currículum del alumno en sesión (nunca confiamos en un ID del formulario)
        Curriculum curriculum = obtenerOCrearCurriculum(alumnoOpt.get());
        curriculum.setSobreMi(datosFormulario.getSobreMi());
        curriculum.setAptitudes(datosFormulario.getAptitudes());
        curriculum.setCarnetConducir(datosFormulario.isCarnetConducir());
        curriculum.setCochePropio(datosFormulario.isCochePropio());

        curriculumRepository.save(curriculum);
        redirectAttributes.addFlashAttribute("mensajeOk", "Datos del currículum guardados correctamente.");
        return "redirect:/perfil";
    }

    // =========================================================================
    // TITULACIONES
    // =========================================================================

    @PostMapping("/titulacion/agregar")
    @Transactional
    public String agregarTitulacion(
            @ModelAttribute("nuevaTitulacion") Titulacion titulacion,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Optional<Alumno> alumnoOpt = obtenerAlumnoEnSesion(session);
        if (alumnoOpt.isEmpty()) {
            return "redirect:/login";
        }

        if (titulacion.getNombreTitulo() == null || titulacion.getNombreTitulo().isBlank()) {
            redirectAttributes.addFlashAttribute("errorCv", "El nombre de la titulación es obligatorio.");
            return "redirect:/perfil";
        }

        Curriculum curriculum = obtenerOCrearCurriculum(alumnoOpt.get());
        titulacion.setNombreTitulo(titulacion.getNombreTitulo().trim());
        curriculum.agregarTitulacion(titulacion);
        titulacionRepository.save(titulacion);

        redirectAttributes.addFlashAttribute("mensajeOk", "Titulación añadida.");
        return "redirect:/perfil";
    }

    @PostMapping("/titulacion/eliminar/{id}")
    @Transactional
    public String eliminarTitulacion(
            @PathVariable("id") Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return eliminarElementoPropio(
                session,
                titulacionRepository.findById(id),
                Titulacion::getCurriculum,
                titulacion -> {
                    titulacion.getCurriculum().getTitulaciones().remove(titulacion);
                    titulacionRepository.delete(titulacion);
                },
                redirectAttributes,
                "Titulación eliminada.");
    }

    // =========================================================================
    // IDIOMAS
    // =========================================================================

    @PostMapping("/idioma/agregar")
    @Transactional
    public String agregarIdioma(
            @ModelAttribute("nuevoIdioma") Idioma idioma,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Optional<Alumno> alumnoOpt = obtenerAlumnoEnSesion(session);
        if (alumnoOpt.isEmpty()) {
            return "redirect:/login";
        }

        if (idioma.getNombre() == null || idioma.getNombre().isBlank()
                || idioma.getNivel() == null || idioma.getNivel().isBlank()) {
            redirectAttributes.addFlashAttribute("errorCv", "Debes indicar el idioma y su nivel.");
            return "redirect:/perfil";
        }

        Curriculum curriculum = obtenerOCrearCurriculum(alumnoOpt.get());
        idioma.setNombre(idioma.getNombre().trim());
        curriculum.agregarIdioma(idioma);
        idiomaRepository.save(idioma);

        redirectAttributes.addFlashAttribute("mensajeOk", "Idioma añadido.");
        return "redirect:/perfil";
    }

    @PostMapping("/idioma/eliminar/{id}")
    @Transactional
    public String eliminarIdioma(
            @PathVariable("id") Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return eliminarElementoPropio(
                session,
                idiomaRepository.findById(id),
                Idioma::getCurriculum,
                idioma -> {
                    idioma.getCurriculum().getIdiomas().remove(idioma);
                    idiomaRepository.delete(idioma);
                },
                redirectAttributes,
                "Idioma eliminado.");
    }

    // =========================================================================
    // EXPERIENCIAS LABORALES PREVIAS
    // =========================================================================

    @PostMapping("/experiencia/agregar")
    @Transactional
    public String agregarExperiencia(
            @ModelAttribute("nuevaExperiencia") ExperienciaLaboral experiencia,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Optional<Alumno> alumnoOpt = obtenerAlumnoEnSesion(session);
        if (alumnoOpt.isEmpty()) {
            return "redirect:/login";
        }

        if (experiencia.getNombreEmpresa() == null || experiencia.getNombreEmpresa().isBlank()
                || experiencia.getPuesto() == null || experiencia.getPuesto().isBlank()
                || experiencia.getFechaInicio() == null) {
            redirectAttributes.addFlashAttribute(
                    "errorCv", "Empresa, puesto y fecha de inicio son obligatorios.");
            return "redirect:/perfil";
        }

        // Validación coherente de fechas cuando el alumno indica fecha de fin
        if (experiencia.getFechaFin() != null
                && experiencia.getFechaFin().isBefore(experiencia.getFechaInicio())) {
            redirectAttributes.addFlashAttribute(
                    "errorCv", "La fecha de fin no puede ser anterior a la fecha de inicio.");
            return "redirect:/perfil";
        }

        Curriculum curriculum = obtenerOCrearCurriculum(alumnoOpt.get());
        experiencia.setNombreEmpresa(experiencia.getNombreEmpresa().trim());
        experiencia.setPuesto(experiencia.getPuesto().trim());
        curriculum.agregarExperiencia(experiencia);
        experienciaLaboralRepository.save(experiencia);

        redirectAttributes.addFlashAttribute("mensajeOk", "Experiencia laboral añadida.");
        return "redirect:/perfil";
    }

    @PostMapping("/experiencia/eliminar/{id}")
    @Transactional
    public String eliminarExperiencia(
            @PathVariable("id") Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return eliminarElementoPropio(
                session,
                experienciaLaboralRepository.findById(id),
                ExperienciaLaboral::getCurriculum,
                experiencia -> {
                    experiencia.getCurriculum().getExperiencias().remove(experiencia);
                    experienciaLaboralRepository.delete(experiencia);
                },
                redirectAttributes,
                "Experiencia laboral eliminada.");
    }

    // =========================================================================
    // MÉTODOS AUXILIARES PRIVADOS
    // =========================================================================

    /**
     * Recupera el Alumno correspondiente al ID guardado en HttpSession.
     * Si no hay sesión o el alumno ya no existe en BD, invalida la sesión por seguridad.
     */
    private Optional<Alumno> obtenerAlumnoEnSesion(HttpSession session) {
        Object idObj = session.getAttribute(AlumnoController.SESSION_ALUMNO_ID);
        if (!(idObj instanceof Long alumnoId)) {
            return Optional.empty();
        }

        Optional<Alumno> alumnoOpt = alumnoRepository.findById(alumnoId);
        if (alumnoOpt.isEmpty()) {
            session.invalidate();
        }
        return alumnoOpt;
    }

    /**
     * Obtiene el currículum existente del alumno o crea uno vacío la primera vez que entra.
     */
    private Curriculum obtenerOCrearCurriculum(Alumno alumno) {
        return curriculumRepository.findByAlumnoId(alumno.getId())
                .orElseGet(() -> curriculumRepository.save(new Curriculum(alumno)));
    }

    /**
     * Helper reutilizable para eliminar cualquier elemento hijo (Titulacion, Idioma o Experiencia)
     * comprobando antes que el alumno esté autenticado y que el registro pertenezca realmente
     * a su propio currículum (evita que alguien borre datos ajenos manipulando el {id} de la URL).
     */
    private <T> String eliminarElementoPropio(
            HttpSession session,
            Optional<T> elementoOpt,
            Function<T, Curriculum> extractorCurriculum,
            Consumer<T> accionEliminar,
            RedirectAttributes redirectAttributes,
            String mensajeOk) {

        Optional<Alumno> alumnoOpt = obtenerAlumnoEnSesion(session);
        if (alumnoOpt.isEmpty()) {
            return "redirect:/login";
        }

        Curriculum curriculumUsuario = obtenerOCrearCurriculum(alumnoOpt.get());

        if (elementoOpt.isPresent()) {
            T elemento = elementoOpt.get();
            Curriculum curriculumElemento = extractorCurriculum.apply(elemento);
            if (curriculumElemento != null && curriculumElemento.getId().equals(curriculumUsuario.getId())) {
                accionEliminar.accept(elemento);
                redirectAttributes.addFlashAttribute("mensajeOk", mensajeOk);
            }
        }

        return "redirect:/perfil";
    }
}
