package com.gestion.contratos.service;

import com.gestion.contratos.dto.AlertDTO;

import java.util.List;

/**
 * Interfaz para el servicio de alertas
 */
public interface AlertService {
    
    /**
     * Obtiene todas las alertas activas del sistema
     * @return Lista de alertas
     */
    List<AlertDTO> getAllAlerts();
    
    /**
     * Genera alertas basadas en los contratos actuales
     * Este método debe ser llamado periódicamente para actualizar las alertas
     */
    void generateAlerts();
}