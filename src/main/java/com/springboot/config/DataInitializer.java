package com.springboot.config;

import com.springboot.entities.Alumno;
import com.springboot.entities.Clase;
import com.springboot.entities.Curriculum;
import com.springboot.entities.Idioma;
import com.springboot.entities.Titulacion;
import com.springboot.entities.Tutor;
import com.springboot.repositories.AlumnoRepository;
import com.springboot.repositories.ClaseRepository;
import com.springboot.repositories.CurriculumRepository;
import com.springboot.repositories.TutorRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner cargarDatosDemo(
            TutorRepository tutorRepository,
            ClaseRepository claseRepository,
            AlumnoRepository alumnoRepository,
            CurriculumRepository curriculumRepository) {

        return args -> {
            if (tutorRepository.count() > 0) {
                return;
            }

            // 1. Tutor de prueba (Login Tutor Altair: tutor@altair.edu / 1234)
            Tutor tutor = new Tutor(
                    "12345678Z",
                    "tutor@altair.edu",
                    "Don",
                    "Tutor",
                    "Altair",
                    "DTA",
                    "1234"
            );
            tutor = tutorRepository.save(tutor);

            // 2. Clase única asignada al tutor (relación 1:1)
            Clase clase = claseRepository.save(new Clase("2º DAW", "2025/2026", tutor));

            // 3. Alumnos de ejemplo (Login Alumno Altair: manuel@altair.edu / 1234)
            List<Alumno> alumnosDemo = List.of(
                    crearAlumno("Manuel", "Martínez", "Gómez", "11111111H", "manuel@altair.edu", "m.martinez@alumnado.altair.edu", clase),
                    crearAlumno("Pablo", "Fernández", "Ruiz", "22222222J", "pablo@altair.edu", "p.fernandez@alumnado.altair.edu", clase),
                    crearAlumno("Daniel", "Sánchez", "Navarro", "33333333P", "daniel@altair.edu", "d.sanchez@alumnado.altair.edu", clase),
                    crearAlumno("Adrián", "Rodríguez", "Torres", "44444444A", "adrian@altair.edu", "a.rodriguez@alumnado.altair.edu", clase),
                    crearAlumno("Álvaro", "Pérez", "Díaz", "55555555K", "alvaro@altair.edu", "a.perez@alumnado.altair.edu", clase),
                    crearAlumno("Diego", "González", "Romero", "66666666Q", "diego@altair.edu", "d.gonzalez@alumnado.altair.edu", clase),
                    crearAlumno("Sergio", "Moreno", "Álvarez", "77777777B", "sergio@altair.edu", "s.moreno@alumnado.altair.edu", clase)
            );

            List<Alumno> guardados = alumnoRepository.saveAll(alumnosDemo);

            // Currículum precargado para el primer alumno
            Alumno primerAlumno = guardados.get(0);
            Curriculum cvPrimerAlumno = new Curriculum(primerAlumno);
            cvPrimerAlumno.setSobreMi("Estudiante de 2º de DAW apasionado por el desarrollo backend con Java y Spring Boot.");
            cvPrimerAlumno.setAptitudes("Java, Spring MVC, Thymeleaf, SQL, Git");
            cvPrimerAlumno.setCarnetConducir(true);
            cvPrimerAlumno.setCochePropio(false);

            Titulacion tit = new Titulacion();
            tit.setNombreTitulo("CFGS Desarrollo de Aplicaciones Web");
            tit.setCentro("Centro Educativo Altair");
            tit.setAnioFinalizacion(2026);
            cvPrimerAlumno.agregarTitulacion(tit);

            Idioma idioma = new Idioma();
            idioma.setNombre("Inglés");
            idioma.setNivel("B2");
            cvPrimerAlumno.agregarIdioma(idioma);

            curriculumRepository.save(cvPrimerAlumno);
        };
    }

    private Alumno crearAlumno(String nombre, String ap1, String ap2, String dni,
                               String correoPersonal, String correoCorp, Clase clase) {
        Alumno a = new Alumno(nombre, ap1, ap2, LocalDate.of(2004, 5, 12), dni, correoPersonal, "1234");
        a.setCorreoCorporativo(correoCorp);
        a.setClase(clase);
        return a;
    }
}