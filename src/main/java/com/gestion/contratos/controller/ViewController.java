package com.gestion.contratos.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador para manejar las vistas de la aplicación
 */
@Controller
public class ViewController {

    /**
     * Maneja la solicitud a la página principal
     * @return Nombre de la plantilla Thymeleaf a renderizar
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }
    
    /**
     * Maneja la solicitud a la página de error
     * @return Nombre de la plantilla Thymeleaf a renderizar
     */
    @GetMapping("/error")
    public String error() {
        return "index";
    }
    
    /**
     * Maneja la solicitud a la página de configuración de Google Sheets
     * @return Nombre de la plantilla Thymeleaf a renderizar
     */
    @GetMapping("/google-sheets-setup")
    public String googleSheetsSetup() {
        return "google-sheets-setup";
    }
}