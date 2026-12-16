package com.springboot.controller;

import com.springboot.dtos.LoginDto;
import com.springboot.dtos.RegistroAlumnoDto;
import com.springboot.services.AlumnoService;
import com.springboot.services.TutorService;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC encargado del acceso de alumnos y tutores:
 * <ul>
 *   <li>Registro de nuevos alumnos ({@code GET/POST /registro}).</li>
 *   <li>Inicio de sesión diferenciado por rol ({@code GET/POST /login}).</li>
 *   <li>Cierre de sesión ({@code POST /logout}).</li>
 * </ul>
 *
 * <p>Siguiendo una arquitectura por capas (como en una API), el controlador
 * NO contiene lógica de negocio ni consultas a base de datos: recibe DTOs desde
 * los formularios HTML, delega el trabajo a {@link AlumnoService} o {@link TutorService}
 * y decide qué vista mostrar o a qué URL redirigir.
 */
@Controller
public class AlumnoController {

    /**
     * Clave fija usada para guardar y leer el ID del alumno autenticado dentro de {@link HttpSession}.
     * Se define como constante pública para reutilizarla en otros controladores sin errores al escribirla.
     */
    public static final String SESSION_ALUMNO_ID = "alumnoId";

    /**
     * Clave fija usada para guardar y leer el ID del tutor autenticado dentro de {@link HttpSession}.
     * Permite a {@link TutorController} verificar que existe una sesión de profesor activa.
     */
    public static final String SESSION_TUTOR_ID = "tutorId";

    private final AlumnoService alumnoService;
    private final TutorService tutorService;

    /**
     * Inyección de dependencias por constructor: Spring pasa automáticamente los beans
     * de {@link AlumnoService} y {@link TutorService} al crear este controlador.
     */
    public AlumnoController(AlumnoService alumnoService, TutorService tutorService) {
        this.alumnoService = alumnoService;
        this.tutorService = tutorService;
    }

    // =========================================================================
    // REGISTRO DE ALUMNO
    // =========================================================================

    /**
     * Muestra el formulario vacío de registro (GET /registro).
     * También acepta "/open" para mantener compatibilidad con la ruta inicial del proyecto.
     *
     * @param model objeto para pasar el DTO vacío a la vista
     * @return plantilla {@code templates/form.html}
     */
    @GetMapping({"/registro", "/open"})
    public String mostrarFormularioRegistro(Model model) {
        // Thymeleaf necesita que exista un atributo llamado "alumno" en el Model
        // para poder enlazar cada <input th:field="*{...}"> con las propiedades de RegistroAlumnoDto.
        model.addAttribute("alumno", new RegistroAlumnoDto());
        return "form";
    }

    /**
     * Recibe los datos enviados desde el formulario de registro (POST /registro).
     *
     * @param registroDto        Spring rellena automáticamente este DTO con los campos del formulario HTML
     * @param model              se usa para devolver mensajes de error si permanecemos en la vista "form"
     * @param redirectAttributes permite enviar mensajes temporales ("flash") tras una redirección
     * @return "form" si hubo errores de validación, o "redirect:/login" si todo fue bien
     */
    @PostMapping("/registro")
    public String registrarAlumno(
            @ModelAttribute("alumno") RegistroAlumnoDto registroDto,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Delegamos al servicio: valida DNI/NIE, comprueba correo/documento únicos y guarda en H2
        Map<String, String> errores = alumnoService.registrarAlumno(registroDto);

        if (!errores.isEmpty()) {
            // Volcamos cada error (errorDni, errorCorreo, errorPassword) al Model para que
            // form.html los muestre con th:if, y devolvemos el DTO para no borrar lo que escribió el alumno
            errores.forEach(model::addAttribute);
            model.addAttribute("alumno", registroDto);
            return "form";
        }

        // Patrón PRG (Post-Redirect-Get): tras un POST exitoso redirigimos con GET a /login
        // para evitar que pulsar F5 reenvíe el formulario. addFlashAttribute guarda el mensaje
        // en sesión solo durante esta redirección y lo borra automáticamente después.
        redirectAttributes.addFlashAttribute(
                "mensajeRegistro",
                "Registro completado correctamente. Ya puedes iniciar sesión con tu correo y contraseña.");
        return "redirect:/login";
    }

    // =========================================================================
    // INICIO Y CIERRE DE SESIÓN
    // =========================================================================

    /**
     * Muestra la página de inicio de sesión (GET /login).
     *
     * @param session sesión HTTP actual del navegador
     * @param model   contenedor de atributos para {@code login.html}
     * @return redirección a "/tutor" o "/perfil" si ya está logueado, o la vista "login" en caso contrario
     */
    @GetMapping("/login")
    public String mostrarLogin(HttpSession session, Model model) {
        // Si el tutor ya tiene una sesión abierta, lo llevamos directamente a su panel
        if (session.getAttribute(SESSION_TUTOR_ID) != null) {
            return "redirect:/tutor";
        }

        // Si el alumno ya tiene una sesión abierta, no tiene sentido pedirle login de nuevo
        if (session.getAttribute(SESSION_ALUMNO_ID) != null) {
            return "redirect:/perfil";
        }

        // Entregamos un LoginDto vacío para el th:object="${loginDto}" de login.html
        // e indicamos qué tarjeta de acceso debe aparecer desplegada por defecto
        model.addAttribute("loginDto", new LoginDto());
        model.addAttribute("rolActivo", "ALUMNO");
        return "login";
    }

    /**
     * Procesa el intento de inicio de sesión (POST /login) distinguiendo entre Tutor y Alumno.
     *
     * @param loginDto DTO con el correo y la contraseña introducidos en {@code login.html}
     * @param rol      identificador oculto del formulario enviado ("TUTOR" o "ALUMNO")
     * @param session  sesión HTTP donde guardaremos el ID del usuario si las credenciales son válidas
     * @param model    para mostrar un mensaje de error en la tarjeta correspondiente si fallan las credenciales
     * @return "login" si falla la autenticación, o redirección a "/tutor" o "/perfil" si es correcta
     */
    @PostMapping("/login")
    public String iniciarSesion(
            @ModelAttribute("loginDto") LoginDto loginDto,
            @RequestParam(name = "rol", defaultValue = "ALUMNO") String rol,
            HttpSession session,
            Model model) {

        // Rama 1: intento de acceso desde el bloque "Tutor Altair"
        if ("TUTOR".equalsIgnoreCase(rol)) {
            Optional<Long> tutorIdOpt = tutorService.autenticar(loginDto);

            if (tutorIdOpt.isEmpty()) {
                // Devolvemos "login" sin redirect para mantener el correo escrito y dejar abierta la tarjeta de tutor
                model.addAttribute("errorLoginTutor", "Correo o contraseña de tutor incorrectos");
                model.addAttribute("rolActivo", "TUTOR");
                return "login";
            }

            // Limpiamos cualquier posible sesión previa de alumno y guardamos únicamente el ID del tutor
            session.removeAttribute(SESSION_ALUMNO_ID);
            session.setAttribute(SESSION_TUTOR_ID, tutorIdOpt.get());
            return "redirect:/tutor";
        }

        // Rama 2: intento de acceso desde el bloque "Alumno Altair" (comportamiento por defecto)
        // El servicio busca al alumno por correo y comprueba si la contraseña coincide
        Optional<Long> alumnoIdOpt = alumnoService.autenticar(loginDto);

        if (alumnoIdOpt.isEmpty()) {
            // Al devolver "login" directamente (sin redirect), loginDto sigue en el Model
            // y Thymeleaf mantiene escrito el correo que había introducido el usuario
            model.addAttribute("errorLogin", "Correo o contraseña incorrectos");
            model.addAttribute("errorLoginAlumno", "Correo o contraseña incorrectos");
            model.addAttribute("rolActivo", "ALUMNO");
            return "login";
        }

        // Guardamos únicamente el ID del alumno en sesión (evita almacenar datos pesados o sensibles)
        session.removeAttribute(SESSION_TUTOR_ID);
        session.setAttribute(SESSION_ALUMNO_ID, alumnoIdOpt.get());
        return "redirect:/perfil";
    }

    /**
     * Cierra la sesión del usuario actual, sea alumno o tutor (POST /logout).
     * Se usa POST en lugar de GET para evitar cierres de sesión accidentales al precargar enlaces.
     *
     * @param session sesión HTTP que se va a destruir
     * @return redirección a la portada ("/")
     */
    @PostMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        // invalidate() borra todos los atributos guardados en la sesión (incluido alumnoId y tutorId)
        session.invalidate();
        return "redirect:/";
    }
}