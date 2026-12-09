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
 * Controlador MVC privado para el área del alumno autenticado (/perfil).
 *
 * <p>{@code @RequestMapping("/perfil")} actúa como prefijo para todas las rutas de esta clase
 * (por ejemplo, {@code @PostMapping("/curriculum")} responde realmente en {@code /perfil/curriculum}).
 *
 * <p>Todas las peticiones verifican primero que exista una sesión válida antes de leer
 * o modificar cualquier dato del currículum.
 */
@Controller
@RequestMapping("/perfil")
public class PerfilController {

    private final AlumnoService alumnoService;
    private final CurriculumService curriculumService;

    /**
     * Inyección por constructor de los dos servicios que necesita esta vista:
     * {@link AlumnoService} para los datos personales de solo lectura y
     * {@link CurriculumService} para consultar/actualizar el currículum.
     */
    public PerfilController(AlumnoService alumnoService, CurriculumService curriculumService) {
        this.alumnoService = alumnoService;
        this.curriculumService = curriculumService;
    }

    // =========================================================================
    // VISTA PRINCIPAL (/perfil)
    // =========================================================================

    /**
     * Carga la vista completa de perfil y currículum del alumno conectado (GET /perfil).
     *
     * @param session sesión HTTP para identificar al alumno autenticado
     * @param model   donde cargamos los datos de lectura y los DTOs vacíos para cada formulario
     * @return "perfil" si hay sesión válida, o "redirect:/login" si no ha iniciado sesión
     */
    @GetMapping
    public String mostrarPerfil(HttpSession session, Model model) {
        Optional<Long> alumnoIdOpt = obtenerAlumnoIdValidoEnSesion(session);
        if (alumnoIdOpt.isEmpty()) {
            // Protección de ruta: si alguien entra a /perfil sin loguearse, lo mandamos a /login
            return "redirect:/login";
        }

        Long alumnoId = alumnoIdOpt.get();

        // 1. Datos personales del alumno proyectados en AlumnoPerfilDto (sin contraseña)
        AlumnoPerfilDto alumnoDto = alumnoService.obtenerPerfilPorId(alumnoId).orElseThrow();

        // 2. Currículum del alumno (si es su primera vez, el servicio crea uno vacío en H2)
        Curriculum curriculum = curriculumService.obtenerOCrearCurriculum(alumnoId);

        // 3. Pasamos todo lo que necesita templates/perfil.html:
        //    - "alumno": datos personales en solo lectura
        //    - "curriculum": contiene las listas (titulaciones, idiomas, experiencias) para las tablas
        //    - "curriculumGeneral": DTO vinculado al formulario de sobreMi, aptitudes, carnet y coche
        //    - "nuevaTitulacion", "nuevoIdioma", "nuevaExperiencia": DTOs vacíos para los 3 mini-formularios
        model.addAttribute("alumno", alumnoDto);
        model.addAttribute("curriculum", curriculum);
        model.addAttribute("curriculumGeneral", curriculumService.mapearDatosGenerales(curriculum));
        model.addAttribute("nuevaTitulacion", new TitulacionDto());
        model.addAttribute("nuevoIdioma", new IdiomaDto());
        model.addAttribute("nuevaExperiencia", new ExperienciaLaboralDto());

        return "perfil";
    }

    // =========================================================================
    // DATOS GENERALES DEL CURRÍCULUM
    // =========================================================================

    /**
     * Guarda el bloque general del currículum: sobre mí, aptitudes, carnet y coche propio
     * (POST /perfil/curriculum).
     */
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

        // Usamos RedirectAttributes + redirect:/perfil (patrón PRG) para mostrar confirmación
        // sin riesgo de duplicar el envío si el usuario recarga la página
        redirectAttributes.addFlashAttribute("mensajeOk", "Datos del currículum guardados correctamente.");
        return "redirect:/perfil";
    }

    // =========================================================================
    // TITULACIONES (ALTA Y BAJA)
    // =========================================================================

    /**
     * Añade una nueva titulación al currículum del alumno (POST /perfil/titulacion/agregar).
     */
    @PostMapping("/titulacion/agregar")
    public String agregarTitulacion(
            @ModelAttribute("nuevaTitulacion") TitulacionDto dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return ejecutarConSesion(session, redirectAttributes,
                () -> curriculumService.agregarTitulacion(obtenerIdDirecto(session), dto),
                "Titulación añadida.");
    }

    /**
     * Elimina una titulación concreta por su ID (POST /perfil/titulacion/eliminar/{id}).
     * {@code @PathVariable("id")} extrae el número que viene en la URL.
     */
    @PostMapping("/titulacion/eliminar/{id}")
    public String eliminarTitulacion(
            @PathVariable("id") Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return ejecutarBajaConSesion(session, redirectAttributes,
                () -> curriculumService.eliminarTitulacion(obtenerIdDirecto(session), id),
                "Titulación eliminada.");
    }

    // =========================================================================
    // IDIOMAS (ALTA Y BAJA)
    // =========================================================================

    /**
     * Añade un nuevo idioma con su nivel al currículum (POST /perfil/idioma/agregar).
     */
    @PostMapping("/idioma/agregar")
    public String agregarIdioma(
            @ModelAttribute("nuevoIdioma") IdiomaDto dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return ejecutarConSesion(session, redirectAttributes,
                () -> curriculumService.agregarIdioma(obtenerIdDirecto(session), dto),
                "Idioma añadido.");
    }

    /**
     * Elimina un idioma del currículum por su ID (POST /perfil/idioma/eliminar/{id}).
     */
    @PostMapping("/idioma/eliminar/{id}")
    public String eliminarIdioma(
            @PathVariable("id") Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return ejecutarBajaConSesion(session, redirectAttributes,
                () -> curriculumService.eliminarIdioma(obtenerIdDirecto(session), id),
                "Idioma eliminado.");
    }

    // =========================================================================
    // EXPERIENCIAS LABORALES (ALTA Y BAJA)
    // =========================================================================

    /**
     * Añade una experiencia laboral previa al currículum (POST /perfil/experiencia/agregar).
     */
    @PostMapping("/experiencia/agregar")
    public String agregarExperiencia(
            @ModelAttribute("nuevaExperiencia") ExperienciaLaboralDto dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return ejecutarConSesion(session, redirectAttributes,
                () -> curriculumService.agregarExperiencia(obtenerIdDirecto(session), dto),
                "Experiencia laboral añadida.");
    }

    /**
     * Elimina una experiencia laboral por su ID (POST /perfil/experiencia/eliminar/{id}).
     */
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
    // MÉTODOS AUXILIARES PRIVADOS (SESIÓN Y REUTILIZACIÓN)
    // =========================================================================

    /**
     * Comprueba si hay un ID guardado en {@link HttpSession} y verifica que ese alumno
     * siga existiendo en H2 (si la BD se reinició o borró, invalida la sesión antigua).
     */
    private Optional<Long> obtenerAlumnoIdValidoEnSesion(HttpSession session) {
        Object idObj = session.getAttribute(AlumnoController.SESSION_ALUMNO_ID);
        // Pattern matching de Java moderno: comprueba el tipo Long y lo asigna a "alumnoId" en un paso
        if (!(idObj instanceof Long alumnoId)) {
            return Optional.empty();
        }

        if (alumnoService.obtenerPerfilPorId(alumnoId).isEmpty()) {
            session.invalidate();
            return Optional.empty();
        }

        return Optional.of(alumnoId);
    }

    /**
     * Lee directamente el ID de sesión (solo debe llamarse tras validar que la sesión existe).
     */
    private Long obtenerIdDirecto(HttpSession session) {
        return (Long) session.getAttribute(AlumnoController.SESSION_ALUMNO_ID);
    }

    /**
     * Plantilla común para los endpoints de "añadir" (titulación, idioma, experiencia).
     * Evita repetir en 3 métodos la comprobación de sesión, la lectura del posible error
     * devuelto por el servicio, el flash message y la redirección final a /perfil.
     */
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

    /**
     * Plantilla común para los endpoints de "eliminar" (titulación, idioma, experiencia).
     * El servicio devuelve {@code true} solo si el elemento existía y pertenecía al alumno en sesión.
     */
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
