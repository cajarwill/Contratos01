package com.gestion.contratos.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO para representar la información de un pedido asociado a un contrato
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    private Long contratoId;
    private String numeroContrato;
    private String numeroPedido;
    private String descripcion;
    private LocalDate fechaPedido;
    private LocalDate fechaEntrega;
    private BigDecimal monto;
    private String estado; // PENDIENTE, ENTREGADO, CANCELADO
    private String solicitante;
    private String proveedor;
    private String observaciones;
}