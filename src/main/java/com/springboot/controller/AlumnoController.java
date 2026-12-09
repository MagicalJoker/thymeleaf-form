package com.springboot.controller;

import com.springboot.dtos.LoginDto;
import com.springboot.dtos.RegistroAlumnoDto;
import com.springboot.services.AlumnoService;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC para el registro (/registro), inicio de sesión (/login) y cierre de sesión (/logout).
 * Siguiendo el patrón por capas de una API, delega toda la lógica de negocio a {@link AlumnoService}
 * y únicamente recibe/devuelve DTOs.
 */
@Controller
public class AlumnoController {

    public static final String SESSION_ALUMNO_ID = "alumnoId";

    private final AlumnoService alumnoService;

    public AlumnoController(AlumnoService alumnoService) {
        this.alumnoService = alumnoService;
    }

    // =========================================================================
    // REGISTRO DE ALUMNO
    // =========================================================================

    @GetMapping({"/registro", "/open"})
    public String mostrarFormularioRegistro(Model model) {
        model.addAttribute("alumno", new RegistroAlumnoDto());
        return "form";
    }

    @PostMapping("/registro")
    public String registrarAlumno(
            @ModelAttribute("alumno") RegistroAlumnoDto registroDto,
            Model model,
            RedirectAttributes redirectAttributes) {

        Map<String, String> errores = alumnoService.registrarAlumno(registroDto);

        if (!errores.isEmpty()) {
            errores.forEach(model::addAttribute);
            model.addAttribute("alumno", registroDto);
            return "form";
        }

        redirectAttributes.addFlashAttribute(
                "mensajeRegistro",
                "Registro completado correctamente. Ya puedes iniciar sesión con tu correo y contraseña.");
        return "redirect:/login";
    }

    // =========================================================================
    // INICIO Y CIERRE DE SESIÓN
    // =========================================================================

    @GetMapping("/login")
    public String mostrarLogin(HttpSession session, Model model) {
        if (session.getAttribute(SESSION_ALUMNO_ID) != null) {
            return "redirect:/perfil";
        }
        model.addAttribute("loginDto", new LoginDto());
        return "login";
    }

    @PostMapping("/login")
    public String iniciarSesion(
            @ModelAttribute("loginDto") LoginDto loginDto,
            HttpSession session,
            Model model) {

        Optional<Long> alumnoIdOpt = alumnoService.autenticar(loginDto);

        if (alumnoIdOpt.isEmpty()) {
            model.addAttribute("errorLogin", "Correo o contraseña incorrectos");
            return "login";
        }

        session.setAttribute(SESSION_ALUMNO_ID, alumnoIdOpt.get());
        return "redirect:/perfil";
    }

    @PostMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
