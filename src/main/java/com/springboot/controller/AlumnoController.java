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
 * Controlador MVC encargado del acceso de alumnos:
 * <ul>
 *   <li>Registro de nuevos alumnos ({@code GET/POST /registro}).</li>
 *   <li>Inicio de sesión ({@code GET/POST /login}).</li>
 *   <li>Cierre de sesión ({@code POST /logout}).</li>
 * </ul>
 *
 * <p>Siguiendo una arquitectura por capas (como en una API), el controlador
 * NO contiene lógica de negocio ni consultas a base de datos: recibe DTOs desde
 * los formularios HTML, delega el trabajo a {@link AlumnoService} y decide qué
 * vista mostrar o a qué URL redirigir.
 */
@Controller
public class AlumnoController {

    /**
     * Clave fija usada para guardar y leer el ID del alumno autenticado dentro de {@link HttpSession}.
     * Se define como constante pública para reutilizarla en otros controladores sin errores al escribirla.
     */
    public static final String SESSION_ALUMNO_ID = "alumnoId";

    private final AlumnoService alumnoService;

    /**
     * Inyección de dependencias por constructor: Spring pasa automáticamente el bean
     * de {@link AlumnoService} al crear este controlador.
     */
    public AlumnoController(AlumnoService alumnoService) {
        this.alumnoService = alumnoService;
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
     * @return redirección a "/perfil" si ya está logueado, o la vista "login" en caso contrario
     */
    @GetMapping("/login")
    public String mostrarLogin(HttpSession session, Model model) {
        // Si el alumno ya tiene una sesión abierta, no tiene sentido pedirle login de nuevo
        if (session.getAttribute(SESSION_ALUMNO_ID) != null) {
            return "redirect:/perfil";
        }

        // Entregamos un LoginDto vacío para el th:object="${loginDto}" de login.html
        model.addAttribute("loginDto", new LoginDto());
        return "login";
    }

    /**
     * Procesa el intento de inicio de sesión (POST /login).
     *
     * @param loginDto DTO con el correo y la contraseña introducidos en {@code login.html}
     * @param session  sesión HTTP donde guardaremos el ID del alumno si las credenciales son válidas
     * @param model    para mostrar un mensaje de error si fallan las credenciales
     * @return "login" si falla la autenticación, o "redirect:/perfil" si es correcta
     */
    @PostMapping("/login")
    public String iniciarSesion(
            @ModelAttribute("loginDto") LoginDto loginDto,
            HttpSession session,
            Model model) {

        // El servicio busca al alumno por correo y comprueba si la contraseña coincide
        Optional<Long> alumnoIdOpt = alumnoService.autenticar(loginDto);

        if (alumnoIdOpt.isEmpty()) {
            // Al devolver "login" directamente (sin redirect), loginDto sigue en el Model
            // y Thymeleaf mantiene escrito el correo que había introducido el usuario
            model.addAttribute("errorLogin", "Correo o contraseña incorrectos");
            return "login";
        }

        // Guardamos únicamente el ID del alumno en sesión (evita almacenar datos pesados o sensibles)
        session.setAttribute(SESSION_ALUMNO_ID, alumnoIdOpt.get());
        return "redirect:/perfil";
    }

    /**
     * Cierra la sesión del alumno actual (POST /logout).
     * Se usa POST en lugar de GET para evitar cierres de sesión accidentales al precargar enlaces.
     *
     * @param session sesión HTTP que se va a destruir
     * @return redirección a la portada ("/")
     */
    @PostMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        // invalidate() borra todos los atributos guardados en la sesión (incluido alumnoId)
        session.invalidate();
        return "redirect:/";
    }
}
