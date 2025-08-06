package com.gestion.contratos.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO para representar las alertas del sistema
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertDTO {
    private Long id;
    private String tipo; // VENCIMIENTO, PRESUPUESTO_BAJO, EJECUCION_BAJA
    private String mensaje;
    private String severidad; // ALTA, MEDIA, BAJA
    private LocalDate fecha;
    private Long contratoId;
    private String numeroContrato;
    private String nombreContrato;
    
    // Datos específicos según el tipo de alerta
    private LocalDate fechaVencimiento; // Para alertas de vencimiento
    private Integer diasRestantes; // Para alertas de vencimiento
    private BigDecimal presupuestoRestante; // Para alertas de presupuesto bajo
    private Integer porcentajePresupuestoRestante; // Para alertas de presupuesto bajo
    private Integer porcentajeEjecucion; // Para alertas de ejecución baja
}