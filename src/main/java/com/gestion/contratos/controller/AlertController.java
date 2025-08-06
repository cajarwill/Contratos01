package com.gestion.contratos.controller;

import com.gestion.contratos.dto.AlertDTO;
import com.gestion.contratos.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST para la gestión de alertas
 */
@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Permitir solicitudes desde cualquier origen para desarrollo
public class AlertController {

    private final AlertService alertService;

    /**
     * Obtiene todas las alertas activas
     * @return Lista de alertas
     */
    @GetMapping
    public ResponseEntity<List<AlertDTO>> getAllAlerts() {
        return ResponseEntity.ok(alertService.getAllAlerts());
    }
    
    /**
     * Fuerza la generación de alertas (útil para pruebas)
     * @return Lista de alertas generadas
     */
    @GetMapping("/generate")
    public ResponseEntity<List<AlertDTO>> generateAlerts() {
        alertService.generateAlerts();
        return ResponseEntity.ok(alertService.getAllAlerts());
    }
}