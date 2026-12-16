package com.springboot.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador MVC de la página principal (portada de la aplicación).
 *
 * <p>Al anotar la clase con {@code @Controller}, Spring MVC sabe que sus métodos
 * devuelven el nombre de una plantilla HTML (en {@code src/main/resources/templates/})
 * que será renderizada por Thymeleaf, y no JSON directo (para eso sería {@code @RestController}).
 */
@Controller
public class indexController {

    /**
     * Atiende las peticiones HTTP GET a la ruta raíz ("/").
     *
     * @param session objeto {@link HttpSession} que representa la sesión del navegador actual
     * @param model   contenedor clave-valor donde metemos datos para que Thymeleaf los lea en {@code index.html}
     * @return nombre de la plantilla Thymeleaf a mostrar ("index" -> {@code templates/index.html})
     */
    @GetMapping("/")
    public String abrir(HttpSession session, Model model) {
        // Comprobamos si en la sesión ya existe el ID del alumno autenticado.
        // Si no es null, significa que el usuario ya inició sesión previamente.
        boolean sesionAlumno = session.getAttribute(AlumnoController.SESSION_ALUMNO_ID) != null;
        boolean sesionTutor = session.getAttribute(AlumnoController.SESSION_TUTOR_ID) != null;

        // Enviamos ese booleano a index.html para que th:if="${sesionActiva}" muestre
        // el botón de acceso directo a su perfil y el botón de cerrar sesión.
        model.addAttribute("sesionActiva", sesionAlumno);
        model.addAttribute("sesionTutorActiva", sesionTutor);
        return "index";
    }
}
