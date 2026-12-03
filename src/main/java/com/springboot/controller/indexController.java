package com.springboot.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador MVC de la página principal (portada).
 */
@Controller
public class indexController {

    /**
     * Atiende la ruta raíz "/" y muestra las opciones de Registro e Inicio de sesión.
     * Si el alumno ya tiene una sesión activa, se lo indicamos a la vista para
     * ofrecerle también un acceso directo a su perfil/currículum.
     */
    @GetMapping("/")
    public String abrir(HttpSession session, Model model) {
        boolean sesionActiva = session.getAttribute(AlumnoController.SESSION_ALUMNO_ID) != null;
        model.addAttribute("sesionActiva", sesionActiva);
        return "index";
    }
}
