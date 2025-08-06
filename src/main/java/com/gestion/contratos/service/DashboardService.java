package com.gestion.contratos.service;

import com.gestion.contratos.dto.DashboardStatsDTO;

/**
 * Interfaz para el servicio del dashboard
 */
public interface DashboardService {
    
    /**
     * Obtiene las estadísticas para el dashboard
     * @return Estadísticas del dashboard
     */
    DashboardStatsDTO getDashboardStats();
}