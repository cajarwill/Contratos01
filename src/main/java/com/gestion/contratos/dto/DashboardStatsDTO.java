package com.gestion.contratos.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

/**
 * DTO para representar las estadísticas del dashboard
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDTO {
    // Estadísticas generales
    private Integer totalContratos;
    private Integer contratosActivos;
    private Integer contratosFinalizados;
    private Integer contratosCancelados;
    
    // Estadísticas financieras
    private BigDecimal presupuestoTotalAsignado;
    private BigDecimal presupuestoTotalEjecutado;
    private Double porcentajePresupuestoEjecutado;
    
    // Estadísticas de rendimiento
    private Double porcentajeEjecucionPromedio;
    
    // Distribución por categorías
    private Map<String, Integer> contratosPorCategoria;
    
    // Distribución por cliente
    private Map<String, Integer> contratosPorCliente;
    
    // Contratos próximos a vencer (cantidad)
    private Integer contratosProximosAVencer;
}