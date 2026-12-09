package com.springboot;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.springboot.entities.Alumno;
import com.springboot.entities.Curriculum;
import com.springboot.repositories.AlumnoRepository;
import com.springboot.repositories.CurriculumRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 * Pruebas de integración del flujo completo MVC con H2.
 * @Transactional revierte los datos de prueba al terminar cada test para dejar limpia la BD local.
 */
@SpringBootTest
@Transactional
class Proyecto2ApplicationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private AlumnoRepository alumnoRepository;

    @Autowired
    private CurriculumRepository curriculumRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void validaCorrectamenteDniYNie() {
        Alumno a = new Alumno();

        // DNI válido y no válido
        a.setDni("12345678Z");
        assertTrue(a.tieneDocumentoValido());
        a.setDni("12345678A");
        assertFalse(a.tieneDocumentoValido());

        // NIE válidos con X (0), Y (1) y Z (2)
        a.setDni("X1234567L");
        assertTrue(a.tieneDocumentoValido());
        a.setDni("y1234567x");
        assertTrue(a.tieneDocumentoValido());
        a.setDni("Z1234567R");
        assertTrue(a.tieneDocumentoValido());

        // NIE con letra errónea
        a.setDni("X1234567A");
        assertFalse(a.tieneDocumentoValido());
    }

    @Test
    void flujoCompletoRegistroLoginPerfilYCurriculum() throws Exception {
        // 1. Portada muestra las dos opciones
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));

        // 2. Acceso a /perfil sin sesión redirige a /login
        mockMvc.perform(get("/perfil"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        // 3. Registro con documento inválido vuelve al formulario con error
        mockMvc.perform(post("/registro")
                        .param("nombre", "Laura")
                        .param("apellido1", "García")
                        .param("apellido2", "López")
                        .param("fecha", "2001-05-15")
                        .param("dni", "X1234567A")
                        .param("correo", "laura@ejemplo.com")
                        .param("password", "secreta123"))
                .andExpect(status().isOk())
                .andExpect(view().name("form"))
                .andExpect(model().attributeExists("errorDni"));

        // 4. Registro válido con NIE redirige a /login con mensaje flash
        mockMvc.perform(post("/registro")
                        .param("nombre", "Laura")
                        .param("apellido1", "García")
                        .param("apellido2", "López")
                        .param("fecha", "2001-05-15")
                        .param("dni", "x1234567l")
                        .param("correo", "Laura@Ejemplo.com")
                        .param("password", "secreta123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("mensajeRegistro"));

        // 5. Login con contraseña incorrecta permanece en login
        mockMvc.perform(post("/login")
                        .param("correo", "laura@ejemplo.com")
                        .param("password", "incorrecta"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attributeExists("errorLogin"));

        // 6. Login correcto inicia sesión y redirige a /perfil
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/login")
                        .param("correo", "laura@ejemplo.com")
                        .param("password", "secreta123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/perfil"))
                .andReturn()
                .getRequest()
                .getSession(false);

        // 7. /perfil muestra los datos del alumno autenticado
        mockMvc.perform(get("/perfil").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("perfil"))
                .andExpect(content().string(containsString("Laura García López")))
                .andExpect(content().string(containsString("X1234567L")));

        // 8. Guardar datos generales del currículum
        mockMvc.perform(post("/perfil/curriculum").session(session)
                        .param("sobreMi", "Estudiante de DAW apasionada por Java.")
                        .param("aptitudes", "Java, Spring Boot, SQL")
                        .param("carnetConducir", "true")
                        .param("cochePropio", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/perfil"));

        // 9. Añadir titulación, idioma y experiencia laboral
        mockMvc.perform(post("/perfil/titulacion/agregar").session(session)
                        .param("nombreTitulo", "CFGS Desarrollo de Aplicaciones Web")
                        .param("centro", "IES Ejemplo")
                        .param("anioFinalizacion", "2026"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/perfil"));

        mockMvc.perform(post("/perfil/idioma/agregar").session(session)
                        .param("nombre", "Inglés")
                        .param("nivel", "B2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/perfil"));

        mockMvc.perform(post("/perfil/experiencia/agregar").session(session)
                        .param("nombreEmpresa", "Tech Solutions S.L.")
                        .param("puesto", "Desarrolladora Junior")
                        .param("fechaInicio", LocalDate.of(2025, 3, 1).toString())
                        .param("fechaFin", LocalDate.of(2025, 9, 30).toString())
                        .param("descripcion", "Prácticas con Spring MVC y Thymeleaf"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/perfil"));

        Alumno alumnoGuardado = alumnoRepository.findByCorreoIgnoreCase("laura@ejemplo.com").orElseThrow();
        Curriculum cv = curriculumRepository.findByAlumnoId(alumnoGuardado.getId()).orElseThrow();
        assertTrue(cv.isCarnetConducir());
        assertFalse(cv.isCochePropio());

        // 9b. Verificar eliminación de titulación, idioma y experiencia laboral
        Long titId = cv.getTitulaciones().get(0).getId();
        Long idiomaId = cv.getIdiomas().get(0).getId();
        Long expId = cv.getExperiencias().get(0).getId();

        mockMvc.perform(post("/perfil/titulacion/eliminar/" + titId).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/perfil"));
        mockMvc.perform(post("/perfil/idioma/eliminar/" + idiomaId).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/perfil"));
        mockMvc.perform(post("/perfil/experiencia/eliminar/" + expId).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/perfil"));

        Curriculum cvActualizado = curriculumRepository.findByAlumnoId(alumnoGuardado.getId()).orElseThrow();
        assertTrue(cvActualizado.getTitulaciones().isEmpty());
        assertTrue(cvActualizado.getIdiomas().isEmpty());
        assertTrue(cvActualizado.getExperiencias().isEmpty());

        // 10. Cerrar sesión invalida el acceso a /perfil
        mockMvc.perform(post("/logout").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(get("/perfil").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
