package com.springboot.controller;

import com.springboot.model.Alumno;
import com.springboot.repository.AlumnoRepository;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC encargado de la autenticación y el alta de alumnos:
 * registro (/registro), inicio de sesión (/login) y cierre de sesión (/logout).
 */
@Controller
public class AlumnoController {

    /**
     * Nombre del atributo de HttpSession donde guardamos el ID del alumno autenticado.
     * Se define como constante para reutilizarla sin errores tipográficos en otros controladores.
     */
    public static final String SESSION_ALUMNO_ID = "alumnoId";

    private final AlumnoRepository alumnoRepository;

    /**
     * Inyección de dependencias por constructor (recomendada por Spring).
     * Spring inyecta automáticamente la implementación generada de AlumnoRepository.
     */
    public AlumnoController(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    // =========================================================================
    // REGISTRO DE ALUMNO
    // =========================================================================

    /**
     * Muestra el formulario de registro.
     * También atiende la ruta antigua "/open" por si el usuario accede desde un marcador previo.
     */
    @GetMapping({"/registro", "/open"})
    public String mostrarFormularioRegistro(Model model) {
        // Pasamos un objeto Alumno vacío para que Thymeleaf enlace los campos con th:field
        model.addAttribute("alumno", new Alumno());
        return "form";
    }

    /**
     * Procesa el envío del formulario de registro (POST /registro).
     * Valida DNI/NIE, comprueba que correo y documento no estén repetidos,
     * guarda el alumno en H2 y redirige a /login con un mensaje flash de éxito.
     */
    @PostMapping("/registro")
    public String registrarAlumno(
            @ModelAttribute("alumno") Alumno alumno,
            Model model,
            RedirectAttributes redirectAttributes) {

        // 1. Limpiamos espacios sobrantes y normalizamos el formato antes de validar
        String documentoNormalizado = alumno.getDni() != null ? alumno.getDni().trim().toUpperCase() : "";
        String correoNormalizado = alumno.getCorreo() != null ? alumno.getCorreo().trim().toLowerCase() : "";
        alumno.setDni(documentoNormalizado);
        alumno.setCorreo(correoNormalizado);

        boolean hayErrores = false;

        // 2. Validación de DNI o NIE delegada al Modelo (evita duplicar lógica en el controlador)
        if (!alumno.tieneDocumentoValido()) {
            model.addAttribute("errorDni", "DNI o NIE no válido");
            hayErrores = true;
        } else if (alumnoRepository.existsByDni(documentoNormalizado)) {
            model.addAttribute("errorDni", "Ya existe un alumno registrado con ese DNI o NIE");
            hayErrores = true;
        }

        // 3. Validación de correo único y contraseña no vacía
        if (correoNormalizado.isEmpty()) {
            model.addAttribute("errorCorreo", "El correo electrónico es obligatorio");
            hayErrores = true;
        } else if (alumnoRepository.existsByCorreoIgnoreCase(correoNormalizado)) {
            model.addAttribute("errorCorreo", "Ya existe una cuenta registrada con ese correo");
            hayErrores = true;
        }

        if (alumno.getPassword() == null || alumno.getPassword().isBlank()) {
            model.addAttribute("errorPassword", "La contraseña no puede estar vacía");
            hayErrores = true;
        }

        // Si alguna validación falla, volvemos a la vista "form" manteniendo los datos escritos
        if (hayErrores) {
            model.addAttribute("alumno", alumno);
            return "form";
        }

        // 4. Guardamos el nuevo alumno en la base de datos local H2
        alumnoRepository.save(alumno);

        // 5. Patrón PRG (Post-Redirect-Get): redirigimos a /login con un mensaje temporal
        // addFlashAttribute sobrevive exactamente a una redirección y desaparece al recargar
        redirectAttributes.addFlashAttribute(
                "mensajeRegistro",
                "Registro completado correctamente. Ya puedes iniciar sesión con tu correo y contraseña.");
        return "redirect:/login";
    }

    // =========================================================================
    // INICIO Y CIERRE DE SESIÓN
    // =========================================================================

    /**
     * Muestra el formulario de inicio de sesión (GET /login).
     * Si el alumno ya había iniciado sesión, lo enviamos directamente a su perfil.
     */
    @GetMapping("/login")
    public String mostrarLogin(HttpSession session) {
        if (session.getAttribute(SESSION_ALUMNO_ID) != null) {
            return "redirect:/perfil";
        }
        return "login";
    }

    /**
     * Comprueba el correo y la contraseña recibidos del formulario de login (POST /login).
     */
    @PostMapping("/login")
    public String iniciarSesion(
            @RequestParam("correo") String correo,
            @RequestParam("password") String password,
            HttpSession session,
            Model model) {

        String correoLimpio = correo != null ? correo.trim().toLowerCase() : "";
        Optional<Alumno> alumnoOpt = alumnoRepository.findByCorreoIgnoreCase(correoLimpio);

        // Verificamos que exista el alumno y que la contraseña coincida.
        // NOTA: En producción, aquí se usaría passwordEncoder.matches(password, alumno.getPassword()).
        if (alumnoOpt.isEmpty() || !alumnoOpt.get().getPassword().equals(password)) {
            model.addAttribute("errorLogin", "Correo o contraseña incorrectos");
            model.addAttribute("correoIntroducido", correo);
            return "login";
        }

        // Guardamos solo el ID en sesión (más ligero y seguro que guardar toda la entidad)
        session.setAttribute(SESSION_ALUMNO_ID, alumnoOpt.get().getId());
        return "redirect:/perfil";
    }

    /**
     * Cierra la sesión actual invalidando la HttpSession y devuelve al inicio.
     */
    @PostMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
