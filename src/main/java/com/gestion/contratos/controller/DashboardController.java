package com.gestion.contratos.controller;

import com.gestion.contratos.dto.DashboardStatsDTO;
import com.gestion.contratos.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para el dashboard
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Permitir solicitudes desde cualquier origen para desarrollo
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Obtiene las estadísticas para el dashboard
     * @return Estadísticas del dashboard
     */
    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats() {
        return ResponseEntity.ok(dashboardService.getDashboardStats());
    }
}