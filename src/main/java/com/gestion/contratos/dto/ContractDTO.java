package com.gestion.contratos.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO para representar la información de un contrato
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractDTO {
    private Long id;
    private String numero;
    private String nombre;
    private String cliente;
    private String responsable;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private BigDecimal presupuestoTotal;
    private BigDecimal presupuestoEjecutado;
    private String estado; // ACTIVO, FINALIZADO, CANCELADO
    private Integer porcentajeEjecucion;
    private String descripcion;
    private String categoria;
}