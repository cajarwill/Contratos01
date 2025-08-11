package com.gestion.contratos.controller;

import com.gestion.contratos.dto.DashboardStatsDTO;
import com.gestion.contratos.service.DashboardService;
import com.gestion.contratos.service.GoogleSheetsContractService;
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
    private final GoogleSheetsContractService googleSheetsContractService;

    /**
     * Obtiene las estadísticas para el dashboard
     * @return Estadísticas del dashboard
     */
    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats() {
        return ResponseEntity.ok(dashboardService.getDashboardStats());
    }

    /**
     * Obtiene los datos del Dashboard desde la hoja INDICE de CONTRATOS 2025
     * @return Datos raw de la hoja INDICE
     */
    @GetMapping("/indice")
    public ResponseEntity<?> getDashboardDataFromIndice() {
        try {
            java.util.List<java.util.List<Object>> data = googleSheetsContractService.getDashboardDataFromIndice();
            return ResponseEntity.ok(java.util.Map.of(
                "indiceData", data,
                "source", "CONTRATOS 2025 - INDICE",
                "timestamp", System.currentTimeMillis(),
                "totalRows", data != null ? data.size() : 0
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al obtener datos de la hoja INDICE de CONTRATOS 2025: " + e.getMessage());
        }
    }

    /**
     * Obtiene los contratos recientes enriquecidos para el dashboard
     * @return Lista de contratos recientes desde CONTRATOS 2025 con datos detallados
     */
    @GetMapping("/recent-contracts")
    public ResponseEntity<?> getRecentContracts() {
        try {
            // Intentar obtener contratos enriquecidos primero
            java.util.List<com.gestion.contratos.dto.ContractDTO> allContracts = 
                googleSheetsContractService.getRealContractsFromContratos2025();
            
            // Tomar los primeros 5 contratos como "recientes"
            java.util.List<com.gestion.contratos.dto.ContractDTO> recentContracts = allContracts.stream()
                    .limit(5)
                    .collect(java.util.stream.Collectors.toList());
            
            return ResponseEntity.ok(java.util.Map.of(
                "recentContracts", recentContracts,
                "totalContracts", allContracts.size(),
                "source", "CONTRATOS 2025 - ENRIQUECIDO",
                "timestamp", System.currentTimeMillis()
            ));
            
        } catch (Exception e) {
            // Fallback a datos básicos de INDICE
            System.err.println("Error obteniendo contratos enriquecidos, usando datos básicos de INDICE: " + e.getMessage());
            try {
                java.util.List<com.gestion.contratos.dto.ContractDTO> basicContracts = 
                    googleSheetsContractService.getRealContractsFromIndice();
                
                java.util.List<com.gestion.contratos.dto.ContractDTO> recentBasicContracts = basicContracts.stream()
                        .limit(5)
                        .collect(java.util.stream.Collectors.toList());
                
                return ResponseEntity.ok(java.util.Map.of(
                    "recentContracts", recentBasicContracts,
                    "totalContracts", basicContracts.size(),
                    "source", "CONTRATOS 2025 - INDICE BASICO",
                    "timestamp", System.currentTimeMillis()
                ));
            } catch (Exception e2) {
                return ResponseEntity.badRequest().body("Error al obtener contratos recientes: " + e2.getMessage());
            }
        }
    }
}