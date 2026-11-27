package com.springboot.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.springboot.model.Alumno;

@Controller
public class AlumnoController {

    @GetMapping("/open")
    public String openE(Model molde) {
        Alumno obj = new Alumno();
        molde.addAttribute("alumno", obj);
        return "form";
    }

    @PostMapping("/ok")
    public String register(Model molde, Alumno alumno) {
        if (!alumno.tieneDniValido()) {
            molde.addAttribute("alumno", alumno);
            molde.addAttribute("errorDni", "DNI no válido");
            return "form";
        }
        return "redirect:/ok";
    }

    //Validación de DNI. NO NIE
    private boolean dniValido(String dni) {
        if (dni == null || !dni.matches("^[0-9]{8}[A-Za-z]$")) {
            return false;
        }
        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        int numero = Integer.parseInt(dni.substring(0, 8));
        char letraEsperada = letras.charAt(numero % 23);
        return letraEsperada == Character.toUpperCase(dni.charAt(8));
    }
}