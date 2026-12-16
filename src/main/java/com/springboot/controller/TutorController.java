package com.springboot.controller;

import com.springboot.entities.Alumno;
import com.springboot.entities.Clase;
import com.springboot.entities.Curriculum;
import com.springboot.entities.Tutor;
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
        Optional<Tutor> tutorOpt = obtenerTutorValidoEnSesion(session);
        if (tutorOpt.isEmpty()) {
            return "redirect:/login";
        }

        Tutor tutor = tutorOpt.get();
        Clase clase = tutorService.obtenerClaseDeTutor(tutor.getId()).orElse(null);

        model.addAttribute("tutor", tutor);
        model.addAttribute("clase", clase);
        return "tutor-home";
    }

    @GetMapping("/alumnos")
    public String listarMisAlumnos(
            @RequestParam(name = "page", defaultValue = "0") int page,
            HttpSession session,
            Model model) {

        Optional<Tutor> tutorOpt = obtenerTutorValidoEnSesion(session);
        if (tutorOpt.isEmpty()) {
            return "redirect:/login";
        }

        Tutor tutor = tutorOpt.get();
        Page<Alumno> paginaAlumnos = tutorService.listarAlumnosPaginados(tutor.getId(), page, 5);

        model.addAttribute("tutor", tutor);
        model.addAttribute("paginaAlumnos", paginaAlumnos);
        return "tutor-alumnos";
    }

    @GetMapping("/alumnos/{alumnoId}/cv")
    public String verCurriculumAlumno(
            @PathVariable("alumnoId") Long alumnoId,
            HttpSession session,
            Model model) {

        Optional<Tutor> tutorOpt = obtenerTutorValidoEnSesion(session);
        if (tutorOpt.isEmpty()) {
            return "redirect:/login";
        }

        Tutor tutor = tutorOpt.get();
        Optional<Alumno> alumnoOpt = tutorService.obtenerAlumnoDeTutor(tutor.getId(), alumnoId);
        if (alumnoOpt.isEmpty()) {
            return "redirect:/tutor/alumnos";
        }

        Alumno alumno = alumnoOpt.get();
        Curriculum curriculum = curriculumService.obtenerOCrearCurriculum(alumno.getId());

        model.addAttribute("tutor", tutor);
        model.addAttribute("alumno", alumno);
        model.addAttribute("curriculum", curriculum);
        return "tutor-alumno-cv";
    }

    private Optional<Tutor> obtenerTutorValidoEnSesion(HttpSession session) {
        Object idObj = session.getAttribute(AlumnoController.SESSION_TUTOR_ID);
        if (!(idObj instanceof Long tutorId)) {
            return Optional.empty();
        }
        Optional<Tutor> tutorOpt = tutorService.obtenerPorId(tutorId);
        if (tutorOpt.isEmpty()) {
            session.invalidate();
        }
        return tutorOpt;
    }
}