package com.project.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FrontendController {

    @GetMapping({
            "/",
            "/register",
            "/login",
            "/dashboard",
            "/habits"
    })
    public String forwardToReact() {
        return "forward:/index.html";
    }
}