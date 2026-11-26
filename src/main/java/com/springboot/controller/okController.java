package com.springboot.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class okController {

    @GetMapping("/ok")
    public String ok(){return "todoEstaOk";}
}
