package com.springboot.controller;

import com.springboot.dtos.AlumnoPerfilDto;
import com.springboot.dtos.CurriculumGeneralDto;
import com.springboot.dtos.ExperienciaLaboralDto;
import com.springboot.dtos.IdiomaDto;
import com.springboot.dtos.TitulacionDto;
import com.springboot.entities.Curriculum;
import com.springboot.services.AlumnoService;
import com.springboot.services.CurriculumService;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import java.util.function.Supplier;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC para la vista privada de perfil y currículum del alumno (/perfil).
 * Trabaja exclusivamente con la capa de servicios y DTOs, sin acceder a repositorios.
 */
@Controller
@RequestMapping("/perfil")
public class PerfilController {

    private final AlumnoService alumnoService;
    private final CurriculumService curriculumService;

    public PerfilController(AlumnoService alumnoService, CurriculumService curriculumService) {
        this.alumnoService = alumnoService;
        this.curriculumService = curriculumService;
    }

    @GetMapping
    public String mostrarPerfil(HttpSession session, Model model) {
        Optional<Long> alumnoIdOpt = obtenerAlumnoIdValidoEnSesion(session);
        if (alumnoIdOpt.isEmpty()) {
            return "redirect:/login";
        }

        Long alumnoId = alumnoIdOpt.get();
        AlumnoPerfilDto alumnoDto = alumnoService.obtenerPerfilPorId(alumnoId).orElseThrow();
        Curriculum curriculum = curriculumService.obtenerOCrearCurriculum(alumnoId);

        model.addAttribute("alumno", alumnoDto);
        model.addAttribute("curriculum", curriculum);
        model.addAttribute("curriculumGeneral", curriculumService.mapearDatosGenerales(curriculum));
        model.addAttribute("nuevaTitulacion", new TitulacionDto());
        model.addAttribute("nuevoIdioma", new IdiomaDto());
        model.addAttribute("nuevaExperiencia", new ExperienciaLaboralDto());

        return "perfil";
    }

    @PostMapping("/curriculum")
    public String guardarDatosGenerales(
            @ModelAttribute("curriculumGeneral") CurriculumGeneralDto dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Optional<Long> alumnoIdOpt = obtenerAlumnoIdValidoEnSesion(session);
        if (alumnoIdOpt.isEmpty()) {
            return "redirect:/login";
        }

        curriculumService.actualizarDatosGenerales(alumnoIdOpt.get(), dto);
        redirectAttributes.addFlashAttribute("mensajeOk", "Datos del currículum guardados correctamente.");
        return "redirect:/perfil";
    }

    @PostMapping("/titulacion/agregar")
    public String agregarTitulacion(
            @ModelAttribute("nuevaTitulacion") TitulacionDto dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return ejecutarConSesion(session, redirectAttributes,
                () -> curriculumService.agregarTitulacion(obtenerIdDirecto(session), dto),
                "Titulación añadida.");
    }

    @PostMapping("/titulacion/eliminar/{id}")
    public String eliminarTitulacion(
            @PathVariable("id") Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return ejecutarBajaConSesion(session, redirectAttributes,
                () -> curriculumService.eliminarTitulacion(obtenerIdDirecto(session), id),
                "Titulación eliminada.");
    }

    @PostMapping("/idioma/agregar")
    public String agregarIdioma(
            @ModelAttribute("nuevoIdioma") IdiomaDto dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return ejecutarConSesion(session, redirectAttributes,
                () -> curriculumService.agregarIdioma(obtenerIdDirecto(session), dto),
                "Idioma añadido.");
    }

    @PostMapping("/idioma/eliminar/{id}")
    public String eliminarIdioma(
            @PathVariable("id") Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return ejecutarBajaConSesion(session, redirectAttributes,
                () -> curriculumService.eliminarIdioma(obtenerIdDirecto(session), id),
                "Idioma eliminado.");
    }

    @PostMapping("/experiencia/agregar")
    public String agregarExperiencia(
            @ModelAttribute("nuevaExperiencia") ExperienciaLaboralDto dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return ejecutarConSesion(session, redirectAttributes,
                () -> curriculumService.agregarExperiencia(obtenerIdDirecto(session), dto),
                "Experiencia laboral añadida.");
    }

    @PostMapping("/experiencia/eliminar/{id}")
    public String eliminarExperiencia(
            @PathVariable("id") Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return ejecutarBajaConSesion(session, redirectAttributes,
                () -> curriculumService.eliminarExperiencia(obtenerIdDirecto(session), id),
                "Experiencia laboral eliminada.");
    }

    // =========================================================================
    // HELPERS DE SESIÓN Y REDIRECCIÓN
    // =========================================================================

    private Optional<Long> obtenerAlumnoIdValidoEnSesion(HttpSession session) {
        Object idObj = session.getAttribute(AlumnoController.SESSION_ALUMNO_ID);
        if (!(idObj instanceof Long alumnoId)) {
            return Optional.empty();
        }

        if (alumnoService.obtenerPerfilPorId(alumnoId).isEmpty()) {
            session.invalidate();
            return Optional.empty();
        }

        return Optional.of(alumnoId);
    }

    private Long obtenerIdDirecto(HttpSession session) {
        return (Long) session.getAttribute(AlumnoController.SESSION_ALUMNO_ID);
    }

    private String ejecutarConSesion(
            HttpSession session,
            RedirectAttributes redirectAttributes,
            Supplier<Optional<String>> accion,
            String mensajeOk) {

        if (obtenerAlumnoIdValidoEnSesion(session).isEmpty()) {
            return "redirect:/login";
        }

        Optional<String> errorOpt = accion.get();
        if (errorOpt.isPresent()) {
            redirectAttributes.addFlashAttribute("errorCv", errorOpt.get());
        } else {
            redirectAttributes.addFlashAttribute("mensajeOk", mensajeOk);
        }
        return "redirect:/perfil";
    }

    private String ejecutarBajaConSesion(
            HttpSession session,
            RedirectAttributes redirectAttributes,
            Supplier<Boolean> accionBaja,
            String mensajeOk) {

        if (obtenerAlumnoIdValidoEnSesion(session).isEmpty()) {
            return "redirect:/login";
        }

        if (Boolean.TRUE.equals(accionBaja.get())) {
            redirectAttributes.addFlashAttribute("mensajeOk", mensajeOk);
        }
        return "redirect:/perfil";
    }
}
