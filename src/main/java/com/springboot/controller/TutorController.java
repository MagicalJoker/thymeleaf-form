package com.springboot.controller;

import com.springboot.dtos.AlumnoPerfilDto;
import com.springboot.dtos.AlumnoResumenDto;
import com.springboot.dtos.ClaseDto;
import com.springboot.dtos.TutorPerfilDto;
import com.springboot.entities.Curriculum;
import com.springboot.services.CurriculumService;
import com.springboot.services.TutorService;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/tutor")
public class TutorController {

    private final TutorService tutorService;
    private final CurriculumService curriculumService;

    public TutorController(TutorService tutorService, CurriculumService curriculumService) {
        this.tutorService = tutorService;
        this.curriculumService = curriculumService;
    }

    @GetMapping
    public String panelTutor(HttpSession session, Model model) {
        Optional<Long> tutorIdOpt = obtenerTutorIdValidoEnSesion(session);
        if (tutorIdOpt.isEmpty()) {
            return "redirect:/login";
        }

        Long tutorId = tutorIdOpt.get();
        TutorPerfilDto tutor = tutorService.obtenerPerfilPorId(tutorId).orElseThrow();
        ClaseDto clase = tutorService.obtenerClaseDeTutor(tutorId).orElse(null);

        model.addAttribute("tutor", tutor);
        model.addAttribute("clase", clase);
        return "tutor-home";
    }

    @GetMapping("/alumnos")
    public String listarMisAlumnos(
            @RequestParam(name = "page", defaultValue = "0") int page,
            HttpSession session,
            Model model) {

        Optional<Long> tutorIdOpt = obtenerTutorIdValidoEnSesion(session);
        if (tutorIdOpt.isEmpty()) {
            return "redirect:/login";
        }

        Long tutorId = tutorIdOpt.get();
        Page<AlumnoResumenDto> paginaAlumnos = tutorService.listarAlumnosPaginados(tutorId, page, 5);

        if (paginaAlumnos.getTotalPages() > 0 && page >= paginaAlumnos.getTotalPages()) {
            return "redirect:/tutor/alumnos?page=" + (paginaAlumnos.getTotalPages() - 1);
        }

        TutorPerfilDto tutor = tutorService.obtenerPerfilPorId(tutorId).orElseThrow();
        model.addAttribute("tutor", tutor);
        model.addAttribute("paginaAlumnos", paginaAlumnos);
        return "tutor-alumnos";
    }

    @GetMapping("/alumnos/{alumnoId}/cv")
    public String verCurriculumAlumno(
            @PathVariable("alumnoId") Long alumnoId,
            HttpSession session,
            Model model) {

        Optional<Long> tutorIdOpt = obtenerTutorIdValidoEnSesion(session);
        if (tutorIdOpt.isEmpty()) {
            return "redirect:/login";
        }

        Long tutorId = tutorIdOpt.get();
        Optional<AlumnoPerfilDto> alumnoOpt = tutorService.obtenerAlumnoDeTutor(tutorId, alumnoId);
        if (alumnoOpt.isEmpty()) {
            return "redirect:/tutor/alumnos";
        }

        TutorPerfilDto tutor = tutorService.obtenerPerfilPorId(tutorId).orElseThrow();
        Curriculum curriculum = curriculumService.obtenerOCrearCurriculum(alumnoId);

        model.addAttribute("tutor", tutor);
        model.addAttribute("alumno", alumnoOpt.get());
        model.addAttribute("curriculum", curriculum);
        return "tutor-alumno-cv";
    }

    private Optional<Long> obtenerTutorIdValidoEnSesion(HttpSession session) {
        Object idObj = session.getAttribute(AlumnoController.SESSION_TUTOR_ID);
        if (!(idObj instanceof Long tutorId)) {
            return Optional.empty();
        }
        if (tutorService.obtenerPerfilPorId(tutorId).isEmpty()) {
            session.invalidate();
            return Optional.empty();
        }
        return Optional.of(tutorId);
    }
}